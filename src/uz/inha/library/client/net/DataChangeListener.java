package uz.inha.library.client.net;

import uz.inha.library.common.net.ServerEvent;

/**
 * OBSERVER pattern: serverdan "ma'lumot o'zgardi" xabari kelganda chaqiriladi.
 * Oynalar shu interfeysni amalga oshirib, o'z jadvallarini yangilaydi.
 */
public interface DataChangeListener {
    void onDataChanged(ServerEvent event);

    /** Server bilan aloqa uzilganda. */
    default void onDisconnected() { }
}
