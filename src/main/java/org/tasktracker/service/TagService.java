package org.tasktracker.service;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.tasktracker.dto.request.TagRequest;
import org.tasktracker.dto.response.TagResponse;
import org.tasktracker.exceptions.AppExceptions;
import org.tasktracker.model.Tag;
import org.tasktracker.model.Task;
import org.tasktracker.repository.TagRepository;
import org.tasktracker.repository.TaskRepository;

import java.util.List;

@Service
public class TagService {

    private final TagRepository tagRepository;
    private final TaskRepository taskRepository;

    public TagService(TagRepository tagRepository, TaskRepository taskRepository) {
        this.tagRepository = tagRepository;
        this.taskRepository = taskRepository;
    }

    @Transactional(readOnly = true)
    public List<TagResponse> getAllTags() {
        return tagRepository.findAll(Sort.by("name").ascending()).stream()
                .map(TagResponse::from)
                .toList();
    }

    @Transactional
    public TagResponse createTag(TagRequest request) {
        String normalizedName = request.getName().trim();
        if (tagRepository.existsByNameIgnoreCase(normalizedName)) {
            throw new AppExceptions.ResourceAlreadyExistException("Tag đã tồn tại: " + normalizedName);
        }

        Tag tag = Tag.builder()
                .name(normalizedName)
                .color(request.getColor() != null && !request.getColor().isBlank() ? request.getColor() : "#1877F2")
                .build();
        return TagResponse.from(tagRepository.save(tag));
    }

    @Transactional
    public TagResponse updateTag(Long id, TagRequest request) {
        Tag tag = tagRepository.findById(id)
                .orElseThrow(() -> new AppExceptions.ResourceNotFoundException("Không tìm thấy Tag với id: " + id));

        String normalizedName = request.getName().trim();
        tagRepository.findByNameIgnoreCase(normalizedName)
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new AppExceptions.ResourceAlreadyExistException("Tag đã tồn tại: " + normalizedName);
                });

        tag.setName(normalizedName);
        if (request.getColor() != null && !request.getColor().isBlank()) {
            tag.setColor(request.getColor());
        }
        return TagResponse.from(tagRepository.save(tag));
    }

    @Transactional
    public void deleteTag(Long id) {
        Tag tag = tagRepository.findById(id)
                .orElseThrow(() -> new AppExceptions.ResourceNotFoundException("Không tìm thấy Tag với id: " + id));

        if (tag.getTasks() != null && !tag.getTasks().isEmpty()) {
            for (Task task : tag.getTasks()) {
                task.getTags().remove(tag);
            }
            taskRepository.saveAll(tag.getTasks());
        }
        tagRepository.delete(tag);
    }
}
