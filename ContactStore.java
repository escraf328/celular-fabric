package com.example.celular.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Guarda los contactos en config/celular_contacts.json (en el PC de cada jugador). */
public final class ContactStore {

    public static class Contact {
        public String user;   // nombre del jugador en el mundo, sin @
        public String name;   // como tú lo quieres ver

        public Contact() {
        }

        public Contact(String user, String name) {
            this.user = user;
            this.name = name;
        }
    }

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private ContactStore() {
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("celular_contacts.json");
    }

    public static List<Contact> load() {
        Path f = file();
        try {
            if (!Files.exists(f)) return new ArrayList<>();
            try (Reader r = Files.newBufferedReader(f)) {
                Contact[] arr = GSON.fromJson(r, Contact[].class);
                return arr == null ? new ArrayList<>() : new ArrayList<>(Arrays.asList(arr));
            }
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    public static void save(List<Contact> contacts) {
        try {
            Files.writeString(file(), GSON.toJson(contacts));
        } catch (IOException ignored) {
        }
    }
}
