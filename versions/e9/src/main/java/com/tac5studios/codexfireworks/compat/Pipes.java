package com.tac5studios.codexfireworks.compat;

import net.neoforged.neoforge.transfer.DelegatingResourceHandler;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/** Item handler for hoppers and pipes, limited by the block's {@link PipeRules}. */
public final class Pipes extends DelegatingResourceHandler<ItemResource> {

    private final PipeRules rules;

    public Pipes(PipeRules rules) {
        super(VanillaContainerWrapper.of(rules.container()));
        this.rules = rules;
    }

    @Override
    public boolean isValid(int index, ItemResource resource) {
        return resource.isEmpty() || rules.pipeInsert(index, resource.toStack());
    }

    @Override
    public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        if (!rules.pipeInsert(index, resource.toStack())) return 0;
        return super.insert(index, resource, amount, transaction);
    }

    @Override
    public int insert(ItemResource resource, int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        int done = 0;
        for (int i = 0; i < size() && done < amount; i++) done += insert(i, resource, amount - done, transaction);
        return done;
    }

    @Override
    public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        if (!rules.pipeExtract(index)) return 0;
        return super.extract(index, resource, amount, transaction);
    }

    @Override
    public int extract(ItemResource resource, int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        int done = 0;
        for (int i = 0; i < size() && done < amount; i++) done += extract(i, resource, amount - done, transaction);
        return done;
    }
}
