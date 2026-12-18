package com.unpri.charactermanager.model;

public class Character {
    private String name;
    private CharacterType type;
    private int level;
    private int hitPoints;
    private int attackPower;

    public Character(String name, CharacterType type, int level) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Nama tidak boleh kosong");
        }
        if (type == null) {
            throw new IllegalArgumentException("Role wajib dipilih");
        }
        if (level < 1 || level > 99) {
            throw new IllegalArgumentException("Level harus 1-99");
        }
        if (type == CharacterType.MAGE && level > 60) {
            throw new IllegalArgumentException("Role MAGE maksimal level 60");
        }

        this.name = name.trim();
        this.type = type;
        this.level = level;
        this.hitPoints = 50 + (level * 10);
        this.attackPower = 10 + (level * 3);
    }

    public String getName() {
        return name;
    }

    public CharacterType getType() {
        return type;
    }

    public int getLevel() {
        return level;
    }

    public int getHitPoints() {
        return hitPoints;
    }

    public int getAttackPower() {
        return attackPower;
    }
}