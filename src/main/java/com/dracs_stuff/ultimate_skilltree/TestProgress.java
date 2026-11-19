package com.dracs_stuff.ultimate_skilltree;

import java.util.UUID;

public class TestProgress {
    public static void main(String[] args) {
        SkillSavedData data = new SkillSavedData();
        OwnerId steve = OwnerId.player(UUID.randomUUID());
        NodeId a = NodeId.of("forgeron", "force_1");
        NodeId b = NodeId.of("forgeron", "force_1");
        NodeId autre = NodeId.of("forgeron", "force_2");

        System.out.println("1. avant unlock (attendu false) : " + data.isUnlocked(steve, a));

        data.unlock(steve, a);

        System.out.println("2. après unlock (attendu true) : " + data.isUnlocked(steve, a));
        System.out.println("3. via b, même contenu (attendu true) : " + data.isUnlocked(steve, b));
        System.out.println("4. autre node (attendu false) : " + data.isUnlocked(steve, autre));
        System.out.println("5. propriétaire GLOBAL (attendu false) : " + data.isUnlocked(OwnerId.GLOBAL, a));
        System.out.println("6. a.equals(b) (attendu true) : " + a.equals(b));
    }
}
