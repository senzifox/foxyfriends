stonecutter active "26.3-fabric"

stonecutter parameters {
	val (minecraft, loader) = current.project.split('-', limit = 2)

	properties {
		tags(minecraft, loader)
	}

	constants {
		match(loader, "fabric", "neoforge")
	}

	replacements {
		string(current.parsed < "26.3") {
			replace("import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;", "import net.minecraft.advancements.predicates.ContextAwarePredicate; import net.minecraft.advancements.predicates.entity.EntityPredicate;")
			replace("Optional<Holder<LootItemCondition>>", "Optional<ContextAwarePredicate>")
			replace("LootItemCondition.CODEC.optionalFieldOf", "EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf")
			replace("condition.value().test(", "condition.matches(")
			replace("Validatable.validateHolder(", "Validatable.validate(")
			replace("import com.mojang.renderpearl.api.pipeline.RenderPipeline;", "import com.mojang.blaze3d.pipeline.RenderPipeline;")
			replace("fox.setInvulnerableTime(0);", "fox.invulnerableTime = 0;")
		}
	}
}
