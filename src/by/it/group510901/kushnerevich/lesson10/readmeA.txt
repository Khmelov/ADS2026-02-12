    Задание на уровень А

    Создайте class MyArrayDeque<E>, который реализует интерфейс Deque<E>
    и работает на основе приватного массива типа E[]
    БЕЗ использования других классов СТАНДАРТНОЙ БИБЛИОТЕКИ


    /////////////////////////////////////////////////////////////////////////
    //////               Обязательные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////

                toString()
                size()

                add(E element)
                addFirst(E element)
                addLast(E element)

                element()
                getFirst()
                getLast()

                poll()
                pollFirst()
                pollLast()


    /////////////////////////////////////////////////////////////////////////
    //////               Вспомогательные методы                       ///////
    /////////////////////////////////////////////////////////////////////////

    /**
     * Расширяет массив вдвое, когда он заполнен.
     * Элементы при этом "выпрямляются": новый head = 0, tail = size.
     */
    @SuppressWarnings("unchecked")
    private void ensureCapacity() {
        if (size < elements.length) return; // ещё есть место

        int newCapacity = elements.length * 2;
        E[] newElements = (E[]) new Object[newCapacity];

        // копируем элементы в логическом порядке, начиная с head
        int current = head;
        for (int i = 0; i < size; i++) {
            newElements[i] = elements[current];
            current = (current + 1) % elements.length;
        }

        elements = newElements;
        head = 0;      // теперь массив «выпрямлен»
        tail = size;
    }