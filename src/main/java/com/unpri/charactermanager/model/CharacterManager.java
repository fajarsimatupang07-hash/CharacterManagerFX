
package com.unpri.charactermanager.model;

import java.util.ArrayList;

public class CharacterManager {

    public static final int MAX_CHARACTERS = 20;

    private final ArrayList<Character> characterList;

    public CharacterManager() {
        characterList = new ArrayList<>();
    }

    // Memeriksa kapasitas karakter.
    public boolean isFull() {
        return characterList.size() >= MAX_CHARACTERS;
    }

    // Menambahkan karakter.
    public void addCharacter(Character character) {

        if (character == null) {
            throw new IllegalArgumentException(
                    "Karakter tidak boleh null"
            );
        }

        if (isFull()) {
            throw new IllegalArgumentException(
                    "Kapasitas maksimal 20 karakter tercapai"
            );
        }

        if (isNameTaken(character.getName())) {
            throw new IllegalArgumentException(
                    "Nama sudah dipakai"
            );
        }

        characterList.add(character);
    }

    // Memeriksa apakah nama sudah digunakan.
    public boolean isNameTaken(String name) {

        if (name == null || name.isBlank()) {
            return false;
        }

        String target = name.trim();

        for (Character character : characterList) {

            if (character.getName() != null
                    && character.getName().equalsIgnoreCase(target)) {
                return true;
            }
        }

        return false;
    }

    // Mencari karakter berdasarkan nama.
    public Character findByName(String name) {

        if (name == null) {
            return null;
        }

        for (Character character : characterList) {

            if (character.getName() != null
                    && character.getName().equalsIgnoreCase(name.trim())) {
                return character;
            }
        }

        return null;
    }

    // Menghapus karakter berdasarkan nama.
    public boolean removeCharacter(String name) {

        Character target = findByName(name);

        if (target != null) {
            return characterList.remove(target);
        }

        return false;
    }

    // Mengambil jumlah seluruh karakter.
    public int getTotalCharacters() {
        return characterList.size();
    }

    // Mengambil salinan daftar karakter.
    public ArrayList<Character> getAllCharacters() {
        return new ArrayList<>(characterList);
    }

    // Menghitung rata-rata level.
    public double getAverageLevel() {

        if (characterList.isEmpty()) {
            return 0.0;
        }

        int totalLevel = 0;

        for (Character character : characterList) {
            totalLevel += character.getLevel();
        }

        return (double) totalLevel / characterList.size();
    }

    // Mencari karakter berdasarkan role.
    public ArrayList<Character> findByType(CharacterType type) {

        ArrayList<Character> result = new ArrayList<>();

        if (type == null) {
            return result;
        }

        for (Character character : characterList) {

            if (character.getType() == type) {
                result.add(character);
            }
        }

        return result;
    }

    // Mencari karakter dengan attack power tertinggi.
    public Character findStrongest() {

        if (characterList.isEmpty()) {
            return null;
        }

        Character strongest = characterList.get(0);

        for (Character character : characterList) {

            if (character.getAttackPower()
                    > strongest.getAttackPower()) {
                strongest = character;
            }
        }

        return strongest;
    }
}
