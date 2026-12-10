package radon.jujutsu_kaisen.command.argument;


import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.resources.Identifier;
import radon.jujutsu_kaisen.cursed_technique.CursedTechnique;
import radon.jujutsu_kaisen.cursed_technique.registry.JJKCursedTechniques;

import java.util.concurrent.CompletableFuture;

public class CursedTechniqueArgument implements ArgumentType<Identifier> {
    public static CursedTechniqueArgument cursedTechnique() {
        return new CursedTechniqueArgument();
    }

    public static CursedTechnique getTechnique(CommandContext<CommandSourceStack> pContext, String pArgument) throws CommandSyntaxException {
        Identifier key = pContext.getArgument(pArgument, Identifier.class);
        return JJKCursedTechniques.getValue(key);
    }

    @Override
    public Identifier parse(StringReader pReader) throws CommandSyntaxException {
        return Identifier.read(pReader);
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> pContext, SuggestionsBuilder pBuilder) {
        Object obj = pContext.getSource();

        if (obj instanceof SharedSuggestionProvider) {
            SharedSuggestionProvider.suggestResource(JJKCursedTechniques.CURSED_TECHNIQUE_REGISTRY.keySet(), pBuilder);
        }
        return pBuilder.buildFuture();
    }
}