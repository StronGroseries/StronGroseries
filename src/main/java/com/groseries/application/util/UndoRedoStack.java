package com.groseries.application.util;

import java.util.ArrayDeque;
import java.util.Deque;

public class UndoRedoStack<T> {
    private final Deque<T> undoStack = new ArrayDeque<>();
    private final Deque<T> redoStack = new ArrayDeque<>();
    private final int maxSize;

    public UndoRedoStack(int maxSize) {
        this.maxSize = maxSize;
    }

    public void push(T state) {
        if (undoStack.size() >= maxSize) {
            undoStack.removeFirst();
        }
        undoStack.push(state);
        redoStack.clear();
    }

    public T undo(T currentState) {
        if (undoStack.isEmpty()) return null;
        redoStack.push(currentState);
        return undoStack.pop();
    }

    public T redo(T currentState) {
        if (redoStack.isEmpty()) return null;
        undoStack.push(currentState);
        return redoStack.pop();
    }

    public boolean canUndo() { return !undoStack.isEmpty(); }
    public boolean canRedo() { return !redoStack.isEmpty(); }
    public void clear() { undoStack.clear(); redoStack.clear(); }
}