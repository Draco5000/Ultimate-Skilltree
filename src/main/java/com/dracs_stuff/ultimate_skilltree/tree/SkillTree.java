package com.dracs_stuff.ultimate_skilltree.tree;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.function.Predicate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.dracs_stuff.ultimate_skilltree.progress.PointTypes;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.resources.ResourceLocation;

public record SkillTree(List<SkillNode> nodes, List<PointDeclaration> pointTypes) {

    public static final Codec<SkillTree> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        SkillNode.CODEC.listOf().fieldOf("nodes").forGetter(SkillTree::nodes),
        PointDeclaration.CODEC.listOf().optionalFieldOf("point_types", List.of()).forGetter(SkillTree::pointTypes)
    ).apply(instance, SkillTree::new));

    public SkillTree {
        nodes = List.copyOf(nodes);
        pointTypes = List.copyOf(pointTypes);
    }

    public Optional<SkillNode> findNode(String id) {
        for (SkillNode node : nodes) {
            if (node.id().equals(id)) {
                return Optional.of(node);
            }
        }
        return Optional.empty();
    }

    public List<String> parentsOf(String id) {
        return findNode(id).map(SkillNode::parents).orElse(List.of());
    }

    public boolean parentSatisfied(ResourceLocation treeId, String id, Predicate<NodeId> unlocked) {
        Optional<SkillNode> found = findNode(id);
        if (found.isEmpty()) {
            return false;
        }
        SkillNode node = found.get();

        for (NodeRef via : node.unlockVia()) {
            if (unlocked.test(via.resolve(treeId))) {
                return true;
            }
        }

        List<String> parents = parentsOf(id);
        if (node.parentMode() == ParentMode.NONE || parents.isEmpty()) {
            return true;
        }

        if (node.parentMode() == ParentMode.ANY) {
            for (String parent : parents) {
                if (unlocked.test(NodeId.of(treeId, parent))) {
                    return true;
                }
            }
            return false;
        }

        for (String parent : parents) {
            if (!unlocked.test(NodeId.of(treeId, parent))) {
                return false;
            }
        }
        return true;
    }

    public PointSource sourceOf(ResourceLocation treeId, SkillNode node, ResourceLocation type) {
        NodeId nodeId = NodeId.of(treeId, node.id());

        ResourceLocation imposed = node.pointSources().get(type);
        if (imposed != null) {
            NodeGroup group = NodeGroupManager.groupsOf(nodeId).get(imposed);
            if (group != null) {
                Optional<PointDeclaration> declaration = PointDeclaration.find(group.pointTypes(), type);
                if (declaration.isPresent()) {
                    return sourceFor(declaration.get(), PointSource.group(imposed));
                }
            }
        }

        Optional<PointDeclaration> own = PointDeclaration.find(node.pointTypes(), type);
        if (own.isPresent()) {return sourceFor(own.get(), PointSource.node(nodeId));}

        ResourceLocation bestId = null;
        NodeGroup bestGroup = null;
        PointDeclaration bestDeclaration = null;
        for (Map.Entry<ResourceLocation, NodeGroup> entry : NodeGroupManager.groupsOf(nodeId).entrySet()) {
            NodeGroup group = entry.getValue();
            Optional<PointDeclaration> declaration = PointDeclaration.find(group.pointTypes(), type);
            if (declaration.isPresent() && (bestGroup == null || group.priority() > bestGroup.priority())) {
                bestId = entry.getKey();
                bestGroup = group;
                bestDeclaration = declaration.get();
            }
        }
        if (bestGroup != null) {return sourceFor(bestDeclaration, PointSource.group(bestId));}

        Optional<PointDeclaration> shared = PointDeclaration.find(pointTypes, type);
        if (shared.isPresent()) {return sourceFor(shared.get(), PointSource.tree(treeId));}

        return PointSource.global();
    }

    private static PointSource sourceFor(PointDeclaration declaration, PointSource local) {
        if (declaration.balance() == BalanceScope.GLOBAL) {return PointSource.global();}
        return local;
    }

    public Set<ResourceLocation> allPointTypes() {
        Set<ResourceLocation> result = new LinkedHashSet<>(PointDeclaration.types(pointTypes));
        for (SkillNode node : nodes) {
            result.addAll(PointDeclaration.types(node.pointTypes()));
            for (Map<ResourceLocation, Integer> option : node.costs()) {result.addAll(option.keySet());}
        }
        return result;
    }

    public List<String> validateReferences(ResourceLocation selfId, Map<ResourceLocation, SkillTree> all) {
        List<String> errors = new ArrayList<>();
        for (SkillNode node : nodes) {
            for (NodeRef ref : node.unlockVia()) {
                NodeId target = ref.resolve(selfId);
                SkillTree targetTree = all.get(target.tree());
                if (targetTree == null) {
                    errors.add("Node '" + node.id() + "' has an unlock_via reference to unknown tree '" + target.tree() + "'.");
                } else if (targetTree.findNode(target.node()).isEmpty()) {
                    errors.add("Node '" + node.id() + "' has an unlock_via reference to unknown node '" + target.node() + "' in tree '" + target.tree() + "'.");
                }
            }
        }
        return errors;
    }

    public List<String> validate() {
        List<String> errors = new ArrayList<>();

        Set<String> ids = new HashSet<>();
        for (SkillNode node : nodes) {
            if (!ids.add(node.id())) {
                errors.add("Duplicate node id '" + node.id() + "'");
            }
        }

        Map<String, List<String>> byPositions = new LinkedHashMap<>();
        for (SkillNode node : nodes) {
            String position = "(" + node.x() + "," + node.y() + ")";
            byPositions.computeIfAbsent(position, k -> new ArrayList<>()).add(node.id());
        }
        for (Map.Entry<String, List<String>> entry : byPositions.entrySet()) {
            List<String> sharing = entry.getValue();
            if (sharing.size() > 1) {
                errors.add("Nodes " + joinNames(sharing) + " share the same coordinates " + entry.getKey());
            }
        }

        if (PointDeclaration.hasDuplicateTypes(pointTypes)) {
            errors.add("The tree lists the same point type twice.");
        }
        for (SkillNode node : nodes) {
            if (PointDeclaration.hasDuplicateTypes(node.pointTypes())) {
                errors.add("Node '" + node.id() + "' lists the same point type twice.");
            }
        }

        for (SkillNode node : nodes) {
            for (String parent : node.parents()) {
                if (!ids.contains(parent)) {
                    errors.add("Node '" + node.id() + "' has unknown parent '" + parent + "'");
                }
            }
        }

        for (SkillNode node : nodes) {
            if (reachesItself(node.id(),node.id(), new HashSet<>())) {
                errors.add("Node '" + node.id() + "' is part of a parent loop.");
            }
        }

        return errors;
    }

    private static boolean hasDuplicates(List<ResourceLocation> list) {
        return new HashSet<>(list).size() != list.size();
    }

    private static String joinNames(List<String> names) {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < names.size(); i++) {
            if (i > 0) {
                result.append(i == names.size() - 1 ? " and " : ", ");
            }
            result.append("'").append(names.get(i)).append("'");
        }
        return result.toString();
    }

    private boolean reachesItself(String start, String current, Set<String> visited) {
        for (String parent : parentsOf(current)) {
            if (parent.equals(start)) {
                return true;
            }
            if (visited.add(parent) && reachesItself(start, parent, visited)) {
                return true;
            }
        }
        return false;
    }

    public List<String> nodeIds() {
        List<String> ids = new ArrayList<>();
        for (SkillNode node : nodes) {
            ids.add(node.id());
        }
        return ids;
    }
}
