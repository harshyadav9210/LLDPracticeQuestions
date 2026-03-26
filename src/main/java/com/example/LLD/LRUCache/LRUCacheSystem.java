package com.example.LLD.LRUCache;

import java.util.HashMap;
import java.util.Map;

public class LRUCacheSystem {
    public static void main(String args[]){
        LRUCache<Integer,Integer> lruCache = new LRUCache<>(3);
        lruCache.put(1,1);
        lruCache.put(3,2);
        lruCache.put(10,2);
        lruCache.put(10,4);
        lruCache.get(3);
        lruCache.get(4);
        lruCache.put(4,4);
        lruCache.get(4);


    }

}

class Node<K,V>{
    K key;
    V value;
    Node<K,V> next;
    Node<K,V> prev;

    Node(K key, V value){
        this.key = key;
        this.value = value;
    }
}

class LRUCache<K,V>{
    private final int capacity;
    private Node<K,V> tail;
    private Node<K,V> head;
    private Map<K, Node<K,V>> keyToNodeMap;


    LRUCache(int capacity){
        this.capacity = capacity;
        head = new Node<K,V>(null, null);
        tail = new Node<K,V>(null, null);
        head.next = tail;
        tail.prev = head;
        keyToNodeMap = new HashMap<>();
    }

    private void removeLink(Node<K,V> node){
        Node<K,V> prevNode = node.prev;
        Node<K,V> nextNode = node.next;

        if(prevNode != null){
            prevNode.next = nextNode;
        }

        if(nextNode!=null){
            nextNode.prev = prevNode;
        }

    }

    private void addToLast(Node<K,V> node){
        Node<K,V> beforeTail = tail.prev;

        beforeTail.next = node;
        node.prev = beforeTail;

        node.next = tail;
        tail.prev = node;

    }

    public synchronized V get(int key){
        if(!keyToNodeMap.containsKey(key)){
            return null;
        }

        Node<K,V> node = keyToNodeMap.get(key);
        removeLink(node);

        addToLast(node);

        return node.value;

    }

    public synchronized void put(K key, V value){
        if(keyToNodeMap.containsKey(key)){
            Node<K,V> node = keyToNodeMap.get(key);
            removeLink(node);
            keyToNodeMap.remove(key);
        }

        Node<K,V> newNode = new Node<>(key, value);
        keyToNodeMap.put(key, newNode);

        addToLast(newNode);

        if(keyToNodeMap.size() > capacity){
            keyToNodeMap.remove(head.next.key);
            removeLink(head.next);
        }
    }


}
