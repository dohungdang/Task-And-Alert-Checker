package org.tasktracker.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.tasktracker.dto.request.TagRequest;
import org.tasktracker.dto.response.TagResponse;
import org.tasktracker.exceptions.AppExceptions;
import org.tasktracker.model.Tag;
import org.tasktracker.model.Task;
import org.tasktracker.repository.TagRepository;
import org.tasktracker.repository.TaskRepository;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TagServiceTest {

    @Mock
    private TagRepository tagRepository;
    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private TagService tagService;

    @Test
    void createTag_throwsWhenDuplicateNameExists() {
        when(tagRepository.existsByNameIgnoreCase("Backend")).thenReturn(true);

        assertThatThrownBy(() -> tagService.createTag(new TagRequest(" Backend ", "#FF0000")))
                .isInstanceOf(AppExceptions.ResourceAlreadyExistException.class);
    }

    @Test
    void createTag_savesNormalizedNameAndDefaultColor() {
        when(tagRepository.existsByNameIgnoreCase("Security")).thenReturn(false);
        when(tagRepository.save(any(Tag.class))).thenAnswer(inv -> {
            Tag tag = inv.getArgument(0);
            tag.setId(5L);
            return tag;
        });

        TagResponse response = tagService.createTag(new TagRequest(" Security ", null));

        assertThat(response.getId()).isEqualTo(5L);
        assertThat(response.getName()).isEqualTo("Security");
        assertThat(response.getColor()).isEqualTo("#1877F2");
    }

    @Test
    void deleteTag_detachesTagFromTasksBeforeDeleting() {
        Tag tag = Tag.builder().id(3L).name("Bug").tasks(new HashSet<>()).build();
        Task task = Task.builder().id(10L).tags(new HashSet<>(Set.of(tag))).build();
        tag.getTasks().add(task);

        when(tagRepository.findById(3L)).thenReturn(Optional.of(tag));

        tagService.deleteTag(3L);

        assertThat(task.getTags()).isEmpty();
        verify(taskRepository).saveAll(tag.getTasks());
        verify(tagRepository).delete(tag);
    }
}
