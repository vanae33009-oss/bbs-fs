package mchorse.bbs_mod.forge.core;

import net.minecraft.launchwrapper.IClassTransformer;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

/**
 * Bridges the handful of places where the BBS 2.x API that IRLights was built against and BBS FS disagree about a
 * type (index-keyed entity maps, int replay ids, renamed fields...) and where a plain shim class cannot help.
 * Only classes of the IRLights addon are touched, and any failure leaves the class as it was.
 */
public final class BBSAddonCompatTransformer implements IClassTransformer
{
    private static final org.apache.logging.log4j.Logger LOGGER = org.apache.logging.log4j.LogManager.getLogger("BBSAddonCompat");
    private static final String COMPAT = "mchorse/bbs_mod/forge/compat/IrlCompat";
    private static final String INT_OBJECT_MAP = "io/netty/util/collection/IntObjectMap";

    public byte[] transform(String name, String transformedName, byte[] bytes)
    {
        if (bytes == null || transformedName == null || !transformedName.startsWith("qualet.irlights."))
        {
            return bytes;
        }

        try
        {
            ClassNode node = new ClassNode();

            new ClassReader(bytes).accept(node, 0);

            int changed = 0;

            for (MethodNode method : node.methods)
            {
                for (AbstractInsnNode instruction : method.instructions.toArray())
                {
                    if (instruction instanceof MethodInsnNode)
                    {
                        changed += rewriteCall(method, (MethodInsnNode) instruction);
                    }
                    else if (instruction instanceof FieldInsnNode)
                    {
                        changed += rewriteField(method, (FieldInsnNode) instruction);
                    }
                }
            }

            if (changed == 0)
            {
                return bytes;
            }

            ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_MAXS);

            node.accept(writer);

            return writer.toByteArray();
        }
        catch (Throwable error)
        {
            LOGGER.error("BBS compat patches disabled for " + transformedName + ": " + error);

            return bytes;
        }
    }

    private static int rewriteCall(MethodNode method, MethodInsnNode call)
    {
        if (call.getOpcode() == Opcodes.INVOKEVIRTUAL
            && call.name.equals("getEntities")
            && call.desc.equals("()L" + INT_OBJECT_MAP + ";")
            && (call.owner.equals("mchorse/bbs_mod/film/BaseFilmController") || call.owner.equals("mchorse/bbs_mod/ui/film/controller/UIFilmController")))
        {
            method.instructions.set(call, new MethodInsnNode(Opcodes.INVOKESTATIC, COMPAT, "entities", "(Ljava/lang/Object;)L" + INT_OBJECT_MAP + ";", false));

            return 1;
        }

        if (call.getOpcode() == Opcodes.INVOKESTATIC
            && call.owner.equals("mchorse/bbs_mod/forms/FormUtils")
            && call.name.equals("getValue")
            && call.desc.equals("(Lmchorse/bbs_mod/forms/forms/Form;Ljava/lang/String;)Lmchorse/bbs_mod/settings/values/base/BaseValue;"))
        {
            method.instructions.set(call, new MethodInsnNode(Opcodes.INVOKESTATIC, call.owner, "getProperty",
                "(Lmchorse/bbs_mod/forms/forms/Form;Ljava/lang/String;)Lmchorse/bbs_mod/settings/values/base/BaseValueBasic;", false));

            return 1;
        }

        if (call.getOpcode() == Opcodes.INVOKESTATIC
            && call.owner.equals("mchorse/bbs_mod/BBSModClient")
            && call.name.equals("getGUIScale")
            && call.desc.equals("()I"))
        {
            method.instructions.set(call, new MethodInsnNode(Opcodes.INVOKESTATIC, COMPAT, "guiScale", "()I", false));

            return 1;
        }

        if (call.getOpcode() == Opcodes.INVOKEVIRTUAL
            && call.owner.equals("mchorse/bbs_mod/film/replays/ReplayKeyframes")
            && call.name.equals("get")
            && call.desc.equals("(Ljava/lang/String;)Lmchorse/bbs_mod/utils/keyframes/KeyframeChannel;"))
        {
            method.instructions.set(call, new MethodInsnNode(Opcodes.INVOKESTATIC, COMPAT, "channel",
                "(Lmchorse/bbs_mod/film/replays/ReplayKeyframes;Ljava/lang/String;)Lmchorse/bbs_mod/utils/keyframes/KeyframeChannel;", false));

            return 1;
        }

        return 0;
    }

    private static int rewriteField(MethodNode method, FieldInsnNode field)
    {
        if (field.getOpcode() == Opcodes.GETFIELD
            && field.owner.equals("mchorse/bbs_mod/forms/forms/utils/Anchor")
            && field.name.equals("replay")
            && field.desc.equals("I"))
        {
            method.instructions.set(field, new MethodInsnNode(Opcodes.INVOKESTATIC, COMPAT, "anchorReplay", "(Lmchorse/bbs_mod/forms/forms/utils/Anchor;)I", false));

            return 1;
        }

        if (field.owner.equals("mchorse/bbs_mod/film/replays/Replay")
            && field.name.equals("animation")
            && field.desc.equals("Lmchorse/bbs_mod/film/replays/ReplayKeyframes;"))
        {
            field.name = "keyframes";

            return 1;
        }

        return 0;
    }
}
