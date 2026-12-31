package me.m56738.easyarmorstands.generator;

import me.m56738.easyarmorstands.generator.paper.PaperDocs;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public final class Main {
    private Main() {
    }

    static void main(String[] args) throws IOException {
        if (args.length != 2 || !List.of("update", "check").contains(args[0])) {
            System.err.println("Arguments: <update|check> <docs directory>");
            System.exit(2);
        }

        boolean outdated = false;
        for (DocsFile file : generate(Path.of(args[1]))) {
            if (!file.isOutdated()) {
                continue;
            }
            if (args[0].equals("update")) {
                file.save();
                System.out.println("Updated " + file);
            } else {
                System.err.println(file + " is outdated, run ./gradlew updateDocs");
                outdated = true;
            }
        }
        if (outdated) {
            System.exit(1);
        }
    }

    private static List<DocsFile> generate(Path directory) throws IOException {
        Messages messages = new Messages();
        CommandDocs commands = new CommandDocs(messages);
        ConfigDocs config = new ConfigDocs(messages);
        PaperDocs paper = new PaperDocs();
        PermissionDocs permissions = new PermissionDocs();

        return List.of(
                new DocsFile(directory.resolve("commands.md"))
                        .section("commands", commands.generate(CommandDocs.commonCommands()))
                        .section("paper", commands.generate(paper.commands())),
                new DocsFile(directory.resolve("permissions.md"))
                        .section("general", permissions.generateGeneral())
                        .section("properties", permissions.generateProperties())
                        .section("packs", permissions.generatePacks())
                        .section("entity-types", permissions.generatePackEntityTypes())
                        .section("paper-integrations", paper.generateIntegrationPermissions()),
                new DocsFile(directory.resolve("configuration.md"))
                        .section("options", config.generateOptions())
                        .section("messages", config.generateMessages())
                        .section("paper", paper.generateOptions(config.paths()))
                        .section("paper-integrations", paper.generateIntegrations()));
    }
}
