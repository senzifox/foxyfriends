plugins {
	id("dev.kikugie.loom-back-compat")
}

version = sc.properties["mod.version"]
base.archivesName = "${sc.properties["mod.id"]}-fabric-${sc.current.version}"

val requiredJava = if (sc.current.parsed >= "26.1") JavaVersion.VERSION_25 else JavaVersion.VERSION_21

repositories {
	maven("https://maven.terraformersmc.com/releases") { name = "TerraformersMC" }
	maven("https://maven.isxander.dev/releases") { name = "Xander Maven" }
}

loom {
	splitEnvironmentSourceSets()

	mods {
		register("foxyfriends") {
			sourceSet(sourceSets["main"])
			sourceSet(sourceSets["client"])
		}
	}

	runConfigs.all {
		runDirectory = rootProject.file("run")
	}
}

fabricApi {
	configureTests {
		createSourceSet = true
		modId = "foxyfriends-gametest"
		enableClientGameTests = false
		eula = true
	}
}

dependencies {
	minecraft("com.mojang:minecraft:${sc.current.version}")
	loomx.applyMojangMappings()

	modImplementation("net.fabricmc:fabric-loader:${sc.properties["deps.fabric_loader"]}")
	modImplementation("net.fabricmc.fabric-api:fabric-api:${sc.properties["deps.fabric_api"]}")

	"modClientCompileOnly"("com.terraformersmc:modmenu:${sc.properties["deps.modmenu"]}")
	"modClientCompileOnly"("dev.isxander:yet-another-config-lib:${sc.properties["deps.yacl"]}")
}

java {
	withSourcesJar()
	sourceCompatibility = requiredJava
	targetCompatibility = requiredJava
}

tasks {
	withType<JavaCompile>().configureEach {
		options.encoding = "UTF-8"
		options.release = requiredJava.majorVersion.toInt()
	}

	processResources {
		val expansions = mapOf(
			"version" to sc.properties["mod.version"],
			"minecraft" to sc.properties["mod.mc_compat"],
			"fabric_api" to sc.properties["deps.fabric_api"].substringBefore('+'),
			"java" to requiredJava.majorVersion,
		)
		inputs.properties(expansions)
		filesMatching("fabric.mod.json") { expand(expansions) }
		filesMatching("*.mixins.json") { expand(expansions) }
		exclude("META-INF/neoforge.mods.toml")

		val usesListedAdvancementConditions = sc.current.parsed < "26.3"
		val usesNamedPredicateFields = sc.current.parsed < "26.2"
		inputs.property("usesListedAdvancementConditions", usesListedAdvancementConditions)
		inputs.property("usesNamedPredicateFields", usesNamedPredicateFields)
		doLast {
			if (!usesListedAdvancementConditions) return@doLast

			fun namedPredicateFields(predicate: Map<*, *>): Map<String, Any?> = predicate.entries.associate { (key, value) ->
				val field = key.toString().removePrefix("minecraft:")
				when {
					field == "entity_type" -> "type" to value
					field == "looking_at" -> field to namedPredicateFields(value as Map<*, *>)
					field.startsWith("type_specific/") -> "type_specific" to
						mapOf("type" to "minecraft:${field.removePrefix("type_specific/")}") + namedPredicateFields(value as Map<*, *>)
					else -> field to value
				}
			}

			fun listedCondition(condition: Map<*, *>): List<Map<String, Any?>> {
				val fields = condition.entries.associate { (key, value) ->
					when {
						key == "type" -> "condition" to value
						key == "predicate" && usesNamedPredicateFields -> "predicate" to namedPredicateFields(value as Map<*, *>)
						else -> key.toString() to value
					}
				}
				return listOf(fields)
			}

			destinationDir.walk()
				.filter { it.isFile && it.extension == "json" && "/advancement/" in it.invariantSeparatorsPath }
				.forEach { file ->
					@Suppress("UNCHECKED_CAST")
					val advancement = groovy.json.JsonSlurper().parse(file) as MutableMap<String, Any?>
					@Suppress("UNCHECKED_CAST")
					val criteria = advancement["criteria"] as? Map<String, MutableMap<String, Any?>> ?: return@forEach
					for (criterion in criteria.values) {
						@Suppress("UNCHECKED_CAST")
						val conditions = criterion["conditions"] as? MutableMap<String, Any?> ?: continue
						if (criterion["trigger"] == "minecraft:recipe_unlocked" && "recipes" in conditions) {
							conditions["recipe"] = conditions.remove("recipes")
						}
						conditions.replaceAll { _, condition ->
							if (condition is Map<*, *> && condition["type"] is String) {
								listedCondition(condition)
							} else {
								condition
							}
						}
					}
					file.writeText(groovy.json.JsonOutput.prettyPrint(groovy.json.JsonOutput.toJson(advancement)))
				}
		}
	}

	named<ProcessResources>("processClientResources") {
		val expansions = mapOf("java" to requiredJava.majorVersion)
		inputs.properties(expansions)
		filesMatching("*.mixins.json") { expand(expansions) }
	}

	withType<Jar> {
		val modId = sc.properties["mod.id"]
		inputs.property("modId", modId)
		from(rootProject.file("LICENSE")) { rename { "${it}_$modId" } }
	}

	register<Copy>("collectJars") {
		group = "build"
		from(loomx.modJar.flatMap { it.archiveFile }, loomx.modSourcesJar.flatMap { it.archiveFile })
		into(rootProject.layout.buildDirectory.dir("libs"))
	}
}
