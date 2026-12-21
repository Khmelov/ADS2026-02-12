package by.it.group510901.derebchinskii.lesson09;

public class ListB<E> implements ArrayBackedList<E> {
    private final Storage<E> elements = new Storage<>();

    @Override
    public Storage<E> storage() { return elements; }

    @Override
    public String toString() { return format(); }

    @Override
    public boolean equals(Object other) { return sameElements(other); }

    @Override
    public int hashCode() { return elementHash(); }
}
