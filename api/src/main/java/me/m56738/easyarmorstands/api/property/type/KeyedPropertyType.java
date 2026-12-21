package me.m56738.easyarmorstands.api.property.type;


public interface KeyedPropertyType<K, V> {
    PropertyType<V> get(K key);
}
