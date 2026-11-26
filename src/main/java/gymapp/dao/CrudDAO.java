package gymapp.dao;

import java.util.List;

public interface CrudDAO<T> {

    T create(T t);

    T findById(int id);

    List<T> findAll();

    void update(T t);

    void delete(int id);
}
