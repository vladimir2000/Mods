package ru.scpfoundation.scpmod.entity;

import net.minecraft.ChatFormatting;
import net.minecraft.resources.ResourceLocation;
import ru.scpfoundation.scpmod.SCPMod;

/**
 * Перечисление 13 SCP-объектов мода. Каждый элемент хранит номер объекта,
 * класс содержания и путь к текстуре модели.
 */
public enum ScpType {

    UNKNOWN(-1, "Safe", "scp_unknown"),

    SCP_173(173, "Keter", "scp_173"),
    SCP_096(96, "Euclid", "scp_096"),
    SCP_106(106, "Keter", "scp_106"),
    SCP_049(49, "Euclid", "scp_049"),
    SCP_914(914, "Safe", "scp_914"),
    SCP_999(999, "Safe", "scp_999"),
    SCP_3008(3008, "Euclid", "scp_3008"),
    SCP_513(513, "Euclid", "scp_513"),
    SCP_012(12, "Euclid", "scp_012"),
    SCP_131(131, "Safe", "scp_131"),
    SCP_457(457, "Euclid", "scp_457"),
    SCP_966(966, "Euclid", "scp_966"),
    SCP_035(35, "Keter", "scp_035");

    public final int number;
    public final String objectClass; // Safe / Euclid / Keter
    public final ResourceLocation texture;

    ScpType(int number, String objectClass, String textureName) {
        this.number = number;
        this.objectClass = objectClass;
        this.texture = new ResourceLocation(SCPMod.MODID,
                "textures/entity/" + textureName + ".png");
    }

    public ChatFormatting classColor() {
        return switch (objectClass) {
            case "Safe" -> ChatFormatting.GREEN;
            case "Keter" -> ChatFormatting.DARK_RED;
            default -> ChatFormatting.GOLD;
        };
    }

    public String displayName() {
        return "SCP-" + String.format("%03d", number);
    }
}
