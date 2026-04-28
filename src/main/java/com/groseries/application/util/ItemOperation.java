package com.groseries.application.util;

public class ItemOperation {
    public enum Type { ADD, REMOVE, UPDATE_QUANTITY }
    public final Type type;
    public final Long itemId;
    public final Long listId;
    public final Long productId;
    public final int quantity;
    public final String unit;
    public final String previousProductName;

    private ItemOperation(Type type, Long itemId, Long listId, Long productId, int quantity, String unit, String previousProductName) {
        this.type = type;
        this.itemId = itemId;
        this.listId = listId;
        this.productId = productId;
        this.quantity = quantity;
        this.unit = unit;
        this.previousProductName = previousProductName;
    }

    public static ItemOperation addItem(Long listId, Long productId, int quantity, String unit) {
        return new ItemOperation(Type.ADD, null, listId, productId, quantity, unit, null);
    }

    public static ItemOperation removeItem(Long itemId, Long listId, Long productId, String productName) {
        return new ItemOperation(Type.REMOVE, itemId, listId, productId, 0, null, productName);
    }

    public static ItemOperation updateQuantity(Long itemId, Long listId, int oldQty, String oldUnit) {
        return new ItemOperation(Type.UPDATE_QUANTITY, itemId, listId, null, oldQty, oldUnit, null);
    }
}