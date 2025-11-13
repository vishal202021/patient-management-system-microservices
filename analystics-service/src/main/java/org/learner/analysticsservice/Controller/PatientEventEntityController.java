package org.learner.analysticsservice.Controller;
import org.learner.analysticsservice.Model.PatientEventEntity;
import org.learner.analysticsservice.Service.PatientEventEntityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
import java.util.Map;

@RestController
public class PatientEventEntityController {
    private final PatientEventEntityService patientEventEntityService;
    @Autowired
    public PatientEventEntityController(PatientEventEntityService patientEventEntityService) {
        this.patientEventEntityService = patientEventEntityService;
    }

    @GetMapping("/summary")
    public ResponseEntity<Map<String,Object>> getSummary(){
        Map<String,Object> response = patientEventEntityService.getSummary();
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping("/daily")
    public ResponseEntity<List<Map<String,Object>>> getDaily(){
        List<Map<String,Object>> response=patientEventEntityService.getDaily();
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping("/events")
    public ResponseEntity<List<PatientEventEntity>> getEvents(){
        List<PatientEventEntity> events=patientEventEntityService.getEvents();
        return new ResponseEntity<>(events, HttpStatus.OK);
    }
}
