package pl.edu.studenttasks.service;

import java.util.List;

public interface CrudService<Request, Response> {
    Response create(Request request);
    Response get(Long id);
    List<Response> list();
    Response update(Long id, Request request);
    void softDelete(Long id);
    void hardDelete(Long id);
}
