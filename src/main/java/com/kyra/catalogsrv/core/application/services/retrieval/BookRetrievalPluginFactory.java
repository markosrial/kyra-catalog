package com.kyra.catalogsrv.core.application.services.retrieval;

import com.kyra.catalogsrv.core.application.services.retrieval.plugins.BookRetrievalPlugin;
import com.kyra.catalogsrv.core.domain.catalog.BookSourcePlugin;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class BookRetrievalPluginFactory {

  private final Map<BookSourcePlugin, BookRetrievalPlugin> plugins;


  public BookRetrievalPluginFactory(List<BookRetrievalPlugin> plugins) {

    EnumMap<BookSourcePlugin, BookRetrievalPlugin> map = new EnumMap<>(BookSourcePlugin.class);

    // Load all plugin beans into the map
    plugins.forEach(p -> map.put(p.getSource(), p));

    this.plugins = Collections.unmodifiableMap(map);
  }

  public BookRetrievalPlugin bySourcePlugin(BookSourcePlugin sourcePlugin) {
    return plugins.get(sourcePlugin);
  }

}
