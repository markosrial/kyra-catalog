package com.kyra.catalogsrv.core.application.services.retrieval;

import com.kyra.catalogsrv.core.domain.catalog.BookSourcePlugin;
import com.kyra.catalogsrv.core.domain.common.PageResult;
import com.kyra.catalogsrv.core.domain.exceptions.InstanceNotFoundException;
import com.kyra.catalogsrv.core.domain.retrieval.PluginSearchParams;
import com.kyra.catalogsrv.core.domain.retrieval.RetrievalTask;
import com.kyra.catalogsrv.core.domain.retrieval.exceptions.UnsupportedRetrievalParamsException;
import java.time.Duration;
import java.util.List;
import org.springframework.data.domain.PageRequest;

public interface BookRetrievalTaskService {

  List<String> getPluginSources();

  List<String> getHardcoverQueryTypes();

  RetrievalTask triggerTask(BookSourcePlugin sourcePlugin, PluginSearchParams searchParams)
      throws UnsupportedRetrievalParamsException;


  PageResult<RetrievalTask> getTasks(PageRequest pageOptions);

  PageResult<RetrievalTask> getRecentCompletedTasks(Duration duration, PageRequest pageOptions);

  PageResult<RetrievalTask> getActiveTasks(PageRequest pageOptions);

  RetrievalTask getTask(String taskId) throws InstanceNotFoundException;

  RetrievalTask cancelTask(String taskId) throws InstanceNotFoundException;

}
