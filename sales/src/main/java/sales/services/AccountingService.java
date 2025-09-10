package sales.services;

import sales.dto.JournalDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@FeignClient(name = "accounting-service") // <- nombre registrado en Eureka
public interface AccountingService {

    @PostMapping("/api/journals")
    void createJournal(@RequestBody JournalDto journalDto);
}
