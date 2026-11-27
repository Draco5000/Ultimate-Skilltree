package com.dracs_stuff.ultimate_skilltree;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Set;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record SkillTree(List<SkillNode> nodes) {

    public static final Codec<SkillTree> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        SkillNode.CODEC.listOf().fieldOf("nodes").forGetter(SkillTree::nodes)
    ).apply(instance, SkillTree::new));

    public SkillTree {
        nodes = List.copyOf(nodes);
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
