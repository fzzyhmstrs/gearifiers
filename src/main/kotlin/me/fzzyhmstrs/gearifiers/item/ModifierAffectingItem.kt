package me.fzzyhmstrs.gearifiers.item

import me.fzzyhmstrs.fzzy_core.interfaces.Modifiable
import me.fzzyhmstrs.fzzy_core.item_util.FlavorHelper
import me.fzzyhmstrs.fzzy_core.item_util.FlavorHelper.addFlavorText
import me.fzzyhmstrs.gear_core.GC
import net.minecraft.client.item.TooltipContext
import net.minecraft.entity.player.PlayerEntity
import net.minecraft.item.Item
import net.minecraft.item.ItemStack
import net.minecraft.text.MutableText
import net.minecraft.text.Text
import net.minecraft.util.Hand
import net.minecraft.util.TypedActionResult
import net.minecraft.world.World

abstract class ModifierAffectingItem(settings: Settings): Item(settings) {

    private var glint = false

    private val flavorText: MutableText by lazy{
        FlavorHelper.makeFlavorText(this)
    }

    private val flavorTextDesc: MutableText by lazy{
        FlavorHelper.makeFlavorTextDesc(this)
    }

    override fun appendTooltip(stack: ItemStack, world: World?, tooltip: MutableList<Text>, context: TooltipContext) {
        super.appendTooltip(stack, world, tooltip, context)
        addFlavorText(tooltip, context, flavorText, flavorTextDesc)
    }

    override fun hasGlint(stack: ItemStack): Boolean {
        return if (glint) {
            true
        } else {
            super.hasGlint(stack)
        }
    }

    fun withGlint(): ModifierAffectingItem{
        glint = true
        return this
    }

    override fun use(world: World, user: PlayerEntity, hand: Hand): TypedActionResult<ItemStack> {
        val sealStack = user.getStackInHand(hand)
        
        // Determine target based on which hand the seal is in
        val targetStack = if (hand == Hand.MAIN_HAND) {
            // Seal in main hand -> target offhand (for 2-handed weapons)
            user.inventory.getStack(40) // Slot 40 is offhand
        } else {
            // Seal in offhand -> target main hand (traditional method)
            user.getStackInHand(Hand.MAIN_HAND)
        }
        
        // Validate target
        if (targetStack.isEmpty) return TypedActionResult.fail(sealStack)
        
        val targetItem = targetStack.item
        if (targetItem !is Modifiable) return TypedActionResult.fail(sealStack)
        if (!targetItem.canBeModifiedBy(GC.EquipmentModifierType)) return TypedActionResult.fail(sealStack)
        
        // Apply seal effect
        return modifyOnUse(targetStack, sealStack, world, user, hand)
    }

    abstract fun modifyOnUse(
        stack: ItemStack,               // The item being modified
        modifierAffectingItem: ItemStack, // The seal being used
        world: World, 
        user: PlayerEntity, 
        hand: Hand
    ): TypedActionResult<ItemStack>
}