package net.neoforged.neoforge.server.command;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.network.chat.Component;

import java.util.Arrays;
import java.util.concurrent.CompletableFuture;

public final class EnumArgument {
    private static final DynamicCommandExceptionType INVALID =
            new DynamicCommandExceptionType(v -> Component.literal("Invalid enum value: " + v));

    private EnumArgument() {
    }

    public static <T extends Enum<T>> ArgumentType<T> enumArgument(Class<T> type) {
        return new EnumArgumentType<>(type);
    }

    public record EnumArgumentType<T extends Enum<T>>(Class<T> enumClass) implements ArgumentType<T> {
        @Override
        public T parse(StringReader reader) throws CommandSyntaxException {
            String value = reader.readUnquotedString();
            try {
                return Enum.valueOf(enumClass, value);
            } catch (IllegalArgumentException e) {
                throw INVALID.createWithContext(reader, value);
            }
        }

        @Override
        public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
            Arrays.stream(enumClass.getEnumConstants()).map(Enum::name).forEach(builder::suggest);
            return builder.buildFuture();
        }
    }
}
