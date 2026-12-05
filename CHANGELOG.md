# 1.24.2

- Removed the attribute because I dont like it any more

# 1.24.1

- Fixed compatibility issue with Relics

# 1.24.0

- Removed entity predicate stuff because it sucks
- Added an Air Drag attribute that's mixined to every living entity

# 1.23.0

- ContainerContainer now implements Clearable

# 1.22.0

- ItemStack#isSameItemSameComponents
- Removed "Owner" and "Age" from default cleanEntityNbtKeysStripUniqueness
- Improved AaronItemRegistry#registerSpawnEgg

# 1.21.0

- TexturedLabel
- AaronExtraStreamCodecs#map
- T#registryHolder(Registry<T>)
- Item#registryHolder
- Block#registryHolder
- Fluid#registryHolder
- EntityType#registryHolder
- BlockEntityType#registryHolder
- Improved FilteredSlot
- ContainerSlot
- AttributeFakePlayer

# 1.20.0

- BlockBrokenTrigger
- PlayerActionTrigger
- More advancement helper stuff
- BaseScreen#buttonClicked
- ClientClickedMenuButton#isShiftDown
- <T : Enum<T>>#nextEnum()
- <T : Enum<T>>#prevEnum()
- DyeColor#getNameComponent()

# 1.19.0

- Update KFF to 5.12.0 and Kotlin to 2.4.0 (from 2.1.21)
- InteractionHand.getEquipmentSlot(): EquipmentSlot

# 1.18.1

- Fixed a missing class that didn't get committed

# 1.18.0

- Some useful stuff for held-item container menus
  - HeldItemMenu
  - HeldItemMenuWithoutInventory
  - UnmodifiableSlot

# 1.17.2

- Added useful contracts

# 1.17.1

- Fixed AaronUtil#getGridSpiralPos
- Fixed MenuWithInventory#quickMoveStack when machine slots are added after player inventory slots
- Fixed menu labels moving when you open/close jei etc

# 1.17.0

- ItemWithTooltip
- A LOT of backend renderer changes
- Advancement stuff
- MutableList#shuffle
- AaronLootTableDsl
- Made the other DSLs more DSLy

# 1.16.0

- Fixed the through-walls renderers to work with Sodium

# 1.15.0

- RandomSource#roll
- RandomSource#rollDie
- LevelActor
- BlockPos#furtherThan
- Vec3#furtherThan
- BlockPos#closerThan
- Vec3#closerThan
- Collection#random(RandomSource)
- Collection#randomOrNull(RandomSource)
- AABB#randomX
- AABB#randomY
- AABB#randomZ
- AABB#randomPos
- Player#allItems
- Player#allItemsSequence
- Player#getFirstStack

# 1.14.0

- Added a default MenuWithInventory#quickMoveStack
- AaronClientUtil#getFluidColor and AaronClientUtil#computeFluidColor
	- Uses the tintIndex or the texture, resets on asset reload
- String#toComponent
- String#toGrayComponent

# 1.13.0

- Added a server config
- What NBT keys are removed by `AaronUtil#cleanEntityNbt` can now be configured
- Fix AaronPacket#makeType, and add a second one

# 1.12.0

- ItemStack#toggleUnit
- Improved heal command
- AaronCommandHelper
- AaronPacket#makeType

# 1.11.0

- ItemCatcher

# 1.10.0

- getGridSpiralPos

# 1.9.0

- ContainerContainer
- SimpleContainerBlock

# 1.8.0

- ItemStack#asIngredient with predicate
- AaronExtraStreamCodecs#enumStreamCodec

# 1.7.0

- Fixed ScheduledTaskHandler not handling tasks scheduled with 0 or lower delay
- FluidState#isFluid
- AaronRecipeProvider#shapelessRecipe
- CompoundTag#putUuidIfNotNull
- ObservableMutableSet
- FluidStack#isFluid
- AaronUtil#dropStackAt
- Vector3f#toVec3
- AaronDataComponentRegistry#uuid
- Long#toBlockPos
- Long#toChunkPos
- ItemStack#asIngredient
- IntrinsicHolderTagsProvider$IntrinsicTagAppender<T>#add(vararg values: Holder<T>)
- Block walker stuff
- ItemStack#setUnit
- AaronDataComponentRegistry#registryKey
- AaronDataComponentRegistry#registryHolder
- ModConfigSpec$Builder#section
- ModelBuilder<T>#element
- ModelBuilder<T>$ElementBuilder#face
- ExtractOnlyInvWrapper
- ItemModelBuilder#override
- CompoundTag#saveItems
- CompoundTag#loadItems
- CompoundTag#saveEnergy
- CompoundTag#loadEnergy
- ItemStack#isFull
- AaronItemRegistry.PROPERTIES_SINGLE_STACK
- ModelBuilder<T>#transforms
- ModelBuilder<T>$TransformsBuilder#transform
- ItemLike#withCount
- AaronMobEffectsRegistry#registerSimple
- AaronMobEffectsRegistry#registerSimpleInstantaneous
- Heal command now also feeds
- ItemLike#withoutComponent
- ItemStack#withoutComponent
- IntegerColors
- Int#toRgb
- Int#toArgb
- Int#toRgba
- ModelBuilder<T>#particle
- PoseStack#withPose
- SyncingBlockEntity
- Label offsets in BaseScreen
- AaronClientUtil#getBiomeDisplay

# 1.6.0

- ItemStack#hasEnchantment
- ImprovedEntityPredicate
- Moved many classes

# 1.5.0

- weakMutableSet()
- Entity#isMovingHorizontally()
- Player#giveOrDropStack
- Either#isLeft
- Either#isRight
- AaronUtil#cleanEntityNbt
- Entity#getMinimalTag
- ItemLike#getDefaultInstance
- List<ItemStack>#totalCount
- ItemStack#isNotFull
- AaronUtil#flattenStacks
- Entity#getPovResult
- Holder<Potion>#getAsStack()
- AaronExtraCodecs.UINT_CODEC
- AaronExtraCodecs.UINT_STREAM_CODEC
- AaronDataComponentRegistry#uint
- AaronMobEffectsRegistry
- AaronAdvancementSubProvider

# 1.4.0

### Added

- `/aaron heal`
- Number.toDegrees()
- Number.toRadians()
- Style.withHoverText
- Style.withHoverText
- Style.withClickToRunCommand
- Style.withClickToSuggestCommand
- Style.withClickToOpenUrl
- Style.withClickToCopyToClipboard
- ItemStack.isItem
- BlockBehavior.BlockStateBase.isBlock
- Holder<T>.isHolder
- DamageSource.isDamageSource
- EntityType<*>.isEntity
- Entity.isEntity

# 1.3.0

### Added

- RandomSource.chance

# 1.2.0

### Added

- AaronUtil.getCachedUuid(playerUsernameString)
- Helpers for registration classes
- More packet stuff
- Data Component functions

# 1.1.0

### Added

- Entity.isServerSide

### Changed

- Schedulers are now per Level, rather than just a singular static global one
	- Access from SchedulerExtensions class
	- This was fairly directly ripped out of Lat's VidLib

# 1.0.1

### Fixed

- A couple classes I took from Irregular Implements were still marked as being from II, rather than from here

# 1.0.0

Initial release!