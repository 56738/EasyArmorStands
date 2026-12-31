package me.m56738.easyarmorstands.platform.command;

import com.mojang.brigadier.tree.CommandNode;

import java.util.function.Predicate;

/**
 * A vanilla command which can be used as a redirect target.
 *
 * @param node        The root node of the command.
 * @param requirement The requirement for using the command. Brigadier doesn't check the requirement of a redirect
 *                    target, so this must be added to the redirecting node.
 */
public record VanillaCommand<S>(CommandNode<S> node, Predicate<S> requirement) {
}
