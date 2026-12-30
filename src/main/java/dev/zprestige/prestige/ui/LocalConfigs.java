package dev.zprestige.prestige.ui;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import dev.zprestige.prestige.client.Prestige;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Stream;
import net.fabricmc.loader.api.FabricLoader;

public final class LocalConfigs {
   static final int PAGE = 9;
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   private static boolean ready;
   private static final List<LocalConfigs.Entry> ALL = new ArrayList<>();
   private static int lastTab = -1;
   private static int lastPage = -1;
   private static String lastQuery = null;

   private LocalConfigs() {
   }

   static Path dir() {
      Path base;
      try {
         base = FabricLoader.getInstance().getGameDir();
      } catch (Throwable var2) {
         base = Path.of(".");
      }

      return base.resolve("prestige").resolve("configs");
   }

   static void init() {
      if (!ready) {
         ready = true;
         ConfigsPage.loading = false;
         ConfigsPage.currentUser = CreateConfigPage.username;
         ConfigsPage.onDownload = LocalConfigs::download;
         ConfigsPage.onEdit = c -> {};
         ConfigsPage.onUpdate = c -> WidgetsPage.dialog(1, "Update Config", "Overwrite \"" + c.name + "\" with your current module settings?", () -> update(c));
         ConfigsPage.onDelete = c -> WidgetsPage.dialog(1, "Delete Config", "Delete \"" + c.name + "\"? This cannot be undone.", () -> delete(c));
         ConfigsPage.onPageChange = LocalConfigs::rebuild;
         ConfigsPage.onSearch = () -> {
            ConfigsPage.pageIndex = 0;
            rebuild();
         };
         ConfigsPage.onTabChange = () -> {
            ConfigsPage.pageIndex = 0;
            rebuild();
         };
         reload();
      }
   }

   static void tick() {
      init();
      if (CreateConfigPage.createRequested) {
         CreateConfigPage.createRequested = false;
         create();
      }

      if (ConfigsPage.tab != lastTab || ConfigsPage.pageIndex != lastPage || !ConfigsPage.query.equals(lastQuery)) {
         rebuild();
      }
   }

   static void reload() {
      ALL.clear();
      Path d = dir();

      try {
         Files.createDirectories(d);

         try (Stream<Path> s = Files.list(d)) {
            for (Path p : s.filter(f -> f.getFileName().toString().endsWith(".json"))::iterator) {
               try {
                  LocalConfigs.Entry e = (LocalConfigs.Entry)GSON.fromJson(Files.readString(p, StandardCharsets.UTF_8), LocalConfigs.Entry.class);
                  if (e != null && e.name != null && !e.name.isBlank()) {
                     if (e.tags == null) {
                        e.tags = new ArrayList<>();
                     }

                     e.tags.removeIf(Objects::isNull);
                     if (e.desc == null) {
                        e.desc = "";
                     }

                     if (e.author == null) {
                        e.author = "";
                     }

                     if (e.date == null) {
                        e.date = "";
                     }

                     ALL.add(e);
                  }
               } catch (Throwable var6) {
                  System.out.println("[prestige-ui] config " + p.getFileName() + ": " + var6);
               }
            }
         }
      } catch (IOException var8) {
         System.out.println("[prestige-ui] configs dir: " + var8);
      }

      ALL.sort(Comparator.<LocalConfigs.Entry>comparingInt(ex -> ex.id).reversed());
      rebuild();
   }

   private static Path file(LocalConfigs.Entry e) {
      return dir().resolve(e.id + "_" + e.name.replaceAll("[^A-Za-z0-9_.-]", "_") + ".json");
   }

   private static void write(LocalConfigs.Entry e) {
      try {
         Files.createDirectories(dir());
         deleteFiles(e.id);
         Files.writeString(file(e), GSON.toJson(e), StandardCharsets.UTF_8);
      } catch (IOException var2) {
         System.out.println("[prestige-ui] config save: " + var2);
         WidgetsPage.toast("Could not save config");
      }
   }

   private static void deleteFiles(int id) {
      try (Stream<Path> s = Files.list(dir())) {
         s.filter(f -> f.getFileName().toString().startsWith(id + "_")).forEach(f -> {
            try {
               Files.deleteIfExists(f);
            } catch (IOException var2) {
            }
         });
      } catch (IOException var6) {
      }
   }

   static void rebuild() {
      lastTab = ConfigsPage.tab;
      lastPage = ConfigsPage.pageIndex;
      lastQuery = ConfigsPage.query;
      String q = ConfigsPage.query.trim().toLowerCase(Locale.ROOT);
      List<LocalConfigs.Entry> match = new ArrayList<>();

      for (LocalConfigs.Entry e : ALL) {
         if ((ConfigsPage.tab != 0 || e.visibility == 1)
            && (
               q.isEmpty()
                  || e.name.toLowerCase(Locale.ROOT).contains(q)
                  || e.desc.toLowerCase(Locale.ROOT).contains(q)
                  || e.author.toLowerCase(Locale.ROOT).contains(q)
                  || e.tags.stream().anyMatch(t -> t.toLowerCase(Locale.ROOT).contains(q))
            )) {
            match.add(e);
         }
      }

      List<ConfigsPage.Cfg> out = ConfigsPage.tab == 0 ? ConfigsPage.publicCfgs : ConfigsPage.personalCfgs;
      out.clear();
      int from = 0;
      int to = match.size();
      if (ConfigsPage.tab == 0) {
         int pages = Math.max(1, (match.size() + 9 - 1) / 9);
         ConfigsPage.pageTotal = pages - 1;
         ConfigsPage.pageIndex = Math.max(0, Math.min(ConfigsPage.pageIndex, pages - 1));
         lastPage = ConfigsPage.pageIndex;
         from = ConfigsPage.pageIndex * 9;
         to = Math.min(match.size(), from + 9);
      }

      for (LocalConfigs.Entry ex : match.subList(from, to)) {
         ConfigsPage.Cfg c = new ConfigsPage.Cfg(ex.id, ex.name, ex.downloads, ex.desc, ex.author, ex.date, true, ex.tags.toArray(new String[0]));
         out.add(c);
      }

      ConfigsPage.selected = -1;
   }

   private static LocalConfigs.Entry find(ConfigsPage.Cfg c) {
      for (LocalConfigs.Entry e : ALL) {
         if (e.id == c.id) {
            return e;
         }
      }

      return null;
   }

   private static String snapshot() {
      if (Prestige.configManager == null) {
         return null;
      } else {
         try {
            return Prestige.configManager.saveToJson();
         } catch (Throwable var1) {
            System.out.println("[prestige-ui] snapshot: " + var1);
            return null;
         }
      }
   }

   static void create() {
      String name = CreateConfigPage.name.toString().trim();
      if (name.isEmpty()) {
         WidgetsPage.dialog(2, "Create Config", "Please enter a name for the config.", null);
      } else {
         for (LocalConfigs.Entry e : ALL) {
            if (e.name.equalsIgnoreCase(name)) {
               WidgetsPage.dialog(2, "Create Config", "A config called \"" + e.name + "\" already exists. Use Update on its card instead.", null);
               return;
            }
         }

         String snap = snapshot();
         if (snap == null) {
            WidgetsPage.dialog(2, "Create Config", "The client is not ready yet, try again in a moment.", null);
         } else {
            LocalConfigs.Entry ex = new LocalConfigs.Entry();
            int next = 1;

            for (LocalConfigs.Entry o : ALL) {
               next = Math.max(next, o.id + 1);
            }

            ex.id = next;
            ex.name = name;
            ex.desc = CreateConfigPage.desc.toString().trim();
            ex.author = CreateConfigPage.username;
            ex.date = LocalDate.now().toString();
            ex.visibility = CreateConfigPage.visibility;

            for (int i = 0; i < CreateConfigPage.TAGS.length; i++) {
               if (CreateConfigPage.tagSel[i]) {
                  ex.tags.add(CreateConfigPage.TAGS[i]);
               }
            }

            try {
               ex.data = (JsonObject)GSON.fromJson(snap, JsonObject.class);
            } catch (RuntimeException var6) {
               System.out.println("[prestige-ui] config snapshot: " + var6);
               WidgetsPage.toast("Could not create config");
               return;
            }

            write(ex);
            ALL.add(0, ex);
            CreateConfigPage.name.setLength(0);
            CreateConfigPage.desc.setLength(0);
            Arrays.fill(CreateConfigPage.tagSel, false);
            CreateConfigPage.visibility = 0;
            ConfigsPage.query = "";
            ConfigsPage.setTab(1);
            rebuild();
            WidgetsPage.toast("Config created");
         }
      }
   }

   static void download(ConfigsPage.Cfg c) {
      LocalConfigs.Entry e = find(c);
      if (e == null || e.data == null) {
         WidgetsPage.toast("Config is empty");
      } else if (Prestige.configManager == null) {
         WidgetsPage.toast("Client is not ready");
      } else {
         try {
            Prestige.configManager.loadFromJson(e.data.toString());
            String report = Prestige.configManager.consumeLoadReport();
            e.downloads++;
            c.downloads = e.downloads;
            write(e);
            System.out.println("[prestige-ui] config '" + e.name + "' loaded " + report);
            WidgetsPage.toast("Loaded " + e.name);
         } catch (Throwable var3) {
            System.out.println("[prestige-ui] config load: " + var3);
            WidgetsPage.toast("Failed to load config");
         }
      }
   }

   static void update(ConfigsPage.Cfg c) {
      LocalConfigs.Entry e = find(c);
      String snap = snapshot();
      if (e != null && snap != null) {
         try {
            e.data = (JsonObject)GSON.fromJson(snap, JsonObject.class);
         } catch (RuntimeException var4) {
            System.out.println("[prestige-ui] config snapshot: " + var4);
            WidgetsPage.toast("Could not update config");
            return;
         }

         e.date = LocalDate.now().toString();
         write(e);
         rebuild();
         WidgetsPage.toast("Config updated");
      } else {
         WidgetsPage.toast("Could not update config");
      }
   }

   static void delete(ConfigsPage.Cfg c) {
      LocalConfigs.Entry e = find(c);
      if (e != null) {
         deleteFiles(e.id);
         ALL.remove(e);
         rebuild();
         WidgetsPage.toast("Config deleted");
      }
   }

   static String selfTest() {
      init();
      StringBuilder r = new StringBuilder("CFGTEST");
      CreateConfigPage.name.setLength(0);
      CreateConfigPage.name.append("selftest");
      CreateConfigPage.desc.setLength(0);
      CreateConfigPage.desc.append("round trip");
      CreateConfigPage.visibility = 1;
      int before = ALL.size();
      create();
      r.append(" created=").append(ALL.size() - before);
      LocalConfigs.Entry e = ALL.isEmpty() ? null : ALL.get(0);
      if (e != null && e.name.equals("selftest")) {
         r.append(" file=").append(Files.exists(file(e))).append(" dataKeys=").append(e.data == null ? -1 : e.data.size());
         r.append(" publicCards=").append(ConfigsPage.publicCfgs.size());
         ConfigsPage.Cfg c = ConfigsPage.personalCfgs.stream().filter(x -> x.id == e.id).findFirst().orElse(null);
         if (c == null) {
            return r.append(" FAIL(no card)").toString();
         } else {
            download(c);
            r.append(" downloads=").append(e.downloads);
            update(c);
            delete(c);
            r.append(" afterDelete=").append(ALL.size() - before).append(" file=").append(Files.exists(file(e)));
            return r.toString();
         }
      } else {
         return r.append(" FAIL(no entry)").toString();
      }
   }

   static final class Entry {
      int id;
      String name = "";
      String desc = "";
      String author = "";
      String date = "";
      List<String> tags = new ArrayList<>();
      int visibility;
      int downloads;
      JsonObject data;
   }
}
