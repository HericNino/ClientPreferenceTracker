package hr.tvz.java.entities;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.function.Predicate;

/**
 * Generička klasa za CRUD operacije s jednim parametrom.
 * @param <T> tip entiteta
 */
public class Repository <T>{
    private static final Logger logger= LoggerFactory.getLogger(Repository.class);

    private final Map<Long,T> storage=new HashMap<>();
    private Long nextId = 1L;
    private final Class<T> entityClass;
    public Repository(Class<T> entityClass){
        this.entityClass=entityClass;
        logger.info("Kreiran repozitorij za: {}",entityClass.getSimpleName());
    }

    public T save(T entity){
        if(entity==null){
            throw new IllegalArgumentException("Entity ne može biti null");
        }
        Long id = nextId++;
        storage.put(id, entity);
        logger.info("Spremljen entitet {} s ID-jem {}",entityClass.getSimpleName(),id);
        return entity;
    }

    public Optional<T> findById(Long id){
        return Optional.ofNullable(storage.get(id));
    }

    public List<T> findAll(){
        return new ArrayList<>(storage.values());
    }

    public List<T> findByPredicate(Predicate<T> predicate){
        return storage.values().stream()
                .filter(predicate)
                .toList();
    }

    public boolean delete(Long id){
        T removed = storage.remove(id);
        if(removed!=null){
            logger.info("Obrisan entitet {} s ID-jem: {}",entityClass.getSimpleName(),id);
            return true;
        }
        return false;
    }

    public void update(Long id, T entity) {
        if (storage.containsKey(id)) {
            storage.put(id, entity);
            logger.info("Ažuriran entitet {} s ID-jem: {}",
                    entityClass.getSimpleName(), id);
        } else {
            throw new IllegalArgumentException("Entitet s ID " + id + " ne postoji");
        }
    }

    public int count() {
        return storage.size();
    }

    public void clear() {
        storage.clear();
        logger.info("Repozitorij {} je očišćen", entityClass.getSimpleName());
    }
}
