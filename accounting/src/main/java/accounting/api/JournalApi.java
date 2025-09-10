package accounting.api;

import accounting.dto.JournalDto;
import accounting.bl.RegisterJournal;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/journals")
public class JournalApi {

    private final RegisterJournal journalBl;

    public JournalApi(RegisterJournal journalBl) {
        this.journalBl = journalBl;
    }

    @PostMapping
    public ResponseEntity<Void> createJournalEntry(@RequestBody JournalDto journalDto) {
        System.out.println("📘 Recibido asiento contable: " + journalDto);
        journalBl.registerJournal(journalDto);
        return ResponseEntity.ok().build();
    }
}
