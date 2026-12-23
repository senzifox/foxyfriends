stonecutter active "26.3-fabric"

stonecutter parameters {
	val (minecraft, loader) = current.project.split('-', limit = 2)

	properties {
		tags(minecraft, loader)
	}

	constants {
		match(loader, "fabric", "neoforge")
	}

	val advancementPredicatesPackage = if (current.parsed < "26.2") "net.minecraft.advancements.criterion" else "net.minecraft.advancements.predicates"
	val entityPredicatePackage = if (current.parsed < "26.2") "net.minecraft.advancements.criterion" else "net.minecraft.advancements.predicates.entity"

	replacements {
		string(current.parsed < "26.3") {
			replace("import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;", "import $advancementPredicatesPackage.ContextAwarePredicate; import $entityPredicatePackage.EntityPredicate;")
			replace("Optional<Holder<LootItemCondition>>", "Optional<ContextAwarePredicate>")
			replace("LootItemCondition.CODEC.optionalFieldOf", "EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf")
			replace("condition.value().test(", "condition.matches(")
			replace("Validatable.validateHolder(", "Validatable.validate(")
			replace("import com.mojang.renderpearl.api.pipeline.RenderPipeline;", "import com.mojang.blaze3d.pipeline.RenderPipeline;")
			replace("fox.setInvulnerableTime(0);", "fox.invulnerableTime = 0;")
		}

		string(current.parsed < "26.2") {
			replace("import net.minecraft.advancements.predicates.entity.EntityPredicate;", "import net.minecraft.advancements.criterion.EntityPredicate;")
			replace("import net.minecraft.advancements.predicates.ItemPredicate;", "import net.minecraft.advancements.criterion.ItemPredicate;")
			replace("import net.minecraft.advancements.predicates.MinMaxBounds;", "import net.minecraft.advancements.criterion.MinMaxBounds;")
			replace("import net.minecraft.advancements.triggers.CriteriaTriggers;", "import net.minecraft.advancements.CriteriaTriggers;")
			replace("import net.minecraft.advancements.triggers.CriterionTrigger;", "import net.minecraft.advancements.CriterionTrigger;")
			replace("import net.minecraft.advancements.triggers.PlayerTrigger;", "import net.minecraft.advancements.criterion.PlayerTrigger;")
			replace("import net.minecraft.advancements.triggers.SimpleCriterionTrigger;", "import net.minecraft.advancements.criterion.SimpleCriterionTrigger;")
			replace("Lnet/minecraft/advancements/triggers/PlayerTrigger;", "Lnet/minecraft/advancements/criterion/PlayerTrigger;")
		}

		regex(current.parsed < "26.2") {
			replace("\\bEntityTypes\\b", "EntityType", "(?!)", "")
		}
	}
}
