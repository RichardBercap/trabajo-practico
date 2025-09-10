package accounting.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import accounting.entity.Journal;

public interface JournalRepository extends JpaRepository<Journal, Integer> {
    
}
