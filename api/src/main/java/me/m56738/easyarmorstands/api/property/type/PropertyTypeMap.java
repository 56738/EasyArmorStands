package me.m56738.easyarmorstands.api.property.type;


public interface PropertyTypeMap<K, V> {
    PropertyType<V> get(K key);
}
