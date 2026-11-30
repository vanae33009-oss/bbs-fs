package mchorse.bbs_mod.blocks.entities;

import mchorse.bbs_mod.forms.entities.IEntity;
import net.minecraft.tileentity.TileEntity;

/**
 * BBS 2.x name for a model block's tile entity. Addons built against it (IRLights) look model blocks up by this
 * type; the real implementation is {@link mchorse.bbs_mod.forge.ModelTileEntity}.
 */
public abstract class ModelBlockEntity extends TileEntity
{
    public abstract ModelProperties getProperties();

    public abstract IEntity getEntity();
}
