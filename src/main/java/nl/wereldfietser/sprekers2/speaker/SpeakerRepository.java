package nl.wereldfietser.sprekers2.speaker;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import nl.wereldfietser.sprekers2.domain.Speaker;

import java.util.List;

@ApplicationScoped
public class SpeakerRepository {

    @PersistenceContext(unitName = "sprekersPU")
    private EntityManager entityManager;

    public List<Speaker> findAll() {
        return entityManager.createQuery(
                "SELECT s FROM Speaker s ORDER BY s.fullName",
                Speaker.class
        ).getResultList();
    }

    public Speaker findById(Long id) {
        return entityManager.find(Speaker.class, id);
    }

    @Transactional
    public Speaker save(Speaker speaker) {
        if (speaker.getId() == null) {
            entityManager.persist(speaker);
            return speaker;
        }
        return entityManager.merge(speaker);
    }
}