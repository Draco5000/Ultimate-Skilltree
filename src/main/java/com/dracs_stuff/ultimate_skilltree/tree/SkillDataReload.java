package com.dracs_stuff.ultimate_skilltree.tree;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import com.dracs_stuff.ultimate_skilltree.log.LogCategory;
import com.dracs_stuff.ultimate_skilltree.log.UstLog;

import net.minecraft.resources.ResourceLocation;

public class SkillDataReload {

    private static  Map<ResourceLocation, SkillTree> pendingTrees = null;
    private static Map<ResourceLocation, NodeGroup> pendingGroups = null;

    private SkillDataReload() {}

    static synchronized void submitTrees(Map<ResourceLocation, SkillTree> trees) {
        pendingTrees = trees;
        tryFinish();
    }

    static synchronized void submitGroups(Map<ResourceLocation, NodeGroup> groups) {
        pendingGroups = groups;
        tryFinish();
    }

    private static void tryFinish() {
        if (pendingTrees == null || pendingGroups == null) {return;}

        Map<ResourceLocation, SkillTree> trees = pendingTrees;
        Map<ResourceLocation, NodeGroup> groups = pendingGroups;
        pendingTrees = null;
        pendingGroups = null;

        Map<ResourceLocation, NodeGroup> validGroups = validateGroups(trees, groups);
        SkillTreeManager.publish(checkPointSources(trees, validGroups));
        NodeGroupManager.publish(validGroups);
    }

    private static Map<ResourceLocation, NodeGroup> validateGroups(Map<ResourceLocation, SkillTree> trees, Map<ResourceLocation, NodeGroup> groups) {
        Map<ResourceLocation, NodeGroup> valid = new HashMap<>();

        for (Map.Entry<ResourceLocation, NodeGroup> entry : groups.entrySet()) {
            List<String> errors = checkGroup(trees, entry.getValue());
            if (errors.isEmpty()) {
                valid.put(entry.getKey(), entry.getValue());
            } else {
                for (String error : errors) {
                    UstLog.error(LogCategory.LOAD, "Node group {} is invalid : {}", entry.getKey(), error);
                }
            }
        }

        List<ResourceLocation> ids = new ArrayList<>(valid.keySet());
        Set<ResourceLocation> rejected = new HashSet<>();
        for (int i = 0; i < ids.size(); i++) {
            for (int j = i + 1; j < ids.size(); j++) {
                NodeGroup first = valid.get(ids.get(i));
                NodeGroup second = valid.get(ids.get(j));
                if (first.priority() == second.priority()) {
                    for (NodeId node : first.nodes()) {
                        if (second.nodes().contains(node)) {
                            for (PointDeclaration declaration : first.pointTypes()) {
                                ResourceLocation type = declaration.type();
                                if (PointDeclaration.find(second.pointTypes(), type).isPresent() && !settledByNode(trees, node, type)) {
                                    UstLog.error(LogCategory.LOAD, "Node '{}' of tree '{}' is in groups '{}' and '{}', which both set point type '{}' with priority {}. Both groups are rejected.",
                                        node.node(), node.tree(), ids.get(i), ids.get(j), type, first.priority());
                                    rejected.add(ids.get(i));
                                    rejected.add(ids.get(j));
                                }
                            }
                        }
                    }
                }
            }
        }

        for (ResourceLocation id : rejected) {valid.remove(id);}
        return valid;
    }

    private static List<String> checkGroup(Map<ResourceLocation, SkillTree> trees, NodeGroup group) {
        List<String> errors = new ArrayList<>();

        Set<NodeId> seen = new HashSet<>();
        for (NodeId node : group.nodes()) {
            if (!seen.add(node)) {
                errors.add("Node '" + node.node() + "' of tree '" + node.tree() + "' is listed twice.");
            }
            SkillTree tree = trees.get(node.tree());
            if (tree == null) {
                errors.add("Unknown tree '" + node.tree() + "'.");
            } else if (tree.findNode(node.node()).isEmpty()) {
                errors.add("Unknown node '" + node.node() + "' in tree '" + node.tree() + "'.");
            }
        }

        if (PointDeclaration.hasDuplicateTypes(group.pointTypes())) {
            errors.add("The group lists the same point type twice.");
        }
        return errors;
    }

    private static boolean settledByNode(Map<ResourceLocation, SkillTree> trees ,NodeId node, ResourceLocation type) {
        SkillTree tree = trees.get(node.tree());
        if (tree == null) {return false;}
        Optional<SkillNode> found = tree.findNode(node.node());
        return found.isPresent() && PointDeclaration.find(found.get().pointTypes(), type).isPresent() || found.get().pointSources().containsKey(type);
    }

    private static Map<ResourceLocation, SkillTree> checkPointSources(Map<ResourceLocation, SkillTree> trees, Map<ResourceLocation, NodeGroup> groups) {
        Map<ResourceLocation, SkillTree> valid = new HashMap<>();

        for (Map.Entry<ResourceLocation, SkillTree> entry : trees.entrySet()) {
            ResourceLocation treeId = entry.getKey();
            boolean ok = true;

            for (SkillNode node : entry.getValue().nodes()) {
                for (Map.Entry<ResourceLocation, ResourceLocation> source : node.pointSources().entrySet()) {
                    String error = checkSource(treeId, node, source.getKey(), source.getValue(), groups);
                    if (error != null) {
                        UstLog.error(LogCategory.LOAD, "Skill tree {} is invalid : {}", treeId, error);
                        ok = false;
                    }
                }
            }

            if (ok) {
                valid.put(treeId, entry.getValue());
            }
        }
        return valid;
    }

    private static String checkSource(ResourceLocation treeId, SkillNode node, ResourceLocation type, ResourceLocation groupId, Map<ResourceLocation, NodeGroup> groups) {
        String start = "Node '" + node.id() + "' imposes point type '" + type + "' from group '" + groupId + "'";

        if (PointDeclaration.find(node.pointTypes(), type).isPresent()) {
            return "Node '" + node.id() + "' both declares and imposes point type '" + type + "'.";
        }
        NodeGroup group = groups.get(groupId);
        if (group == null) {
            return start + ", which is unknown or invalid.";
        }
        if (!group.nodes().contains(NodeId.of(treeId, node.id()))) {
            return start + ", which does not contain it.";
        }
        if (PointDeclaration.find(group.pointTypes(), type).isEmpty()) {
            return start + ", which does not declare it.";
        }
        return null;
    }
}
