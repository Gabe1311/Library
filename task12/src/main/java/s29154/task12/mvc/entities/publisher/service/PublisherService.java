package s29154.task12.mvc.entities.publisher.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import s29154.task12.mvc.entities.publisher.Publisher;
import s29154.task12.mvc.entities.publisher.repository.PublisherRepository;

@Service
public class PublisherService {

    @Autowired
    private PublisherRepository publisherRepository;
    public PublisherRepository getPublisherRepository() {
        return publisherRepository;
    }
    public Publisher findByName(String name) {
        return publisherRepository.findByName(name).get();
    }

    public Publisher save(Publisher pub) {
        Publisher publisher = new Publisher();
        publisher.setName(pub.getName());
        return publisherRepository.save(publisher);
    }

    public boolean existByName(String name) {
        return publisherRepository.existsByName(name);
    }
}
