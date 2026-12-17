package com.abdelmoughit.tasks;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
@RestController
@RequestMapping("/api/tasks")
class TaskController {
    private final TaskRepository tasks;
    TaskController(TaskRepository tasks) { this.tasks=tasks; }
    record TaskInput(@NotBlank @Size(max=200) String title, @NotNull Boolean completed) {}
    record TaskView(Long id,String title,boolean completed) {
        static TaskView of(Task t) { return new TaskView(t.id,t.title,t.completed); }
    }
    private Long owner(Jwt jwt) { return Long.valueOf(jwt.getSubject()); }
    private Task owned(Long id,Jwt jwt) {
        return tasks.findByIdAndOwnerId(id,owner(jwt)).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
    @GetMapping List<TaskView> list(@AuthenticationPrincipal Jwt jwt) {
        return tasks.findAllByOwnerIdOrderByIdDesc(owner(jwt)).stream().map(TaskView::of).toList();
    }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    TaskView create(@Valid @RequestBody TaskInput input,@AuthenticationPrincipal Jwt jwt) {
        return TaskView.of(tasks.save(new Task(owner(jwt),input.title().strip(),input.completed())));
    }
    @GetMapping("/{id}") TaskView get(@PathVariable Long id,@AuthenticationPrincipal Jwt jwt) { return TaskView.of(owned(id,jwt)); }
    @PutMapping("/{id}") @Transactional
    TaskView update(@PathVariable Long id,@Valid @RequestBody TaskInput input,@AuthenticationPrincipal Jwt jwt) {
        Task task=owned(id,jwt); task.title=input.title().strip(); task.completed=input.completed(); return TaskView.of(task);
    }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) @Transactional
    void delete(@PathVariable Long id,@AuthenticationPrincipal Jwt jwt) { tasks.delete(owned(id,jwt)); }
}
