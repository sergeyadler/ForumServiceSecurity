package cohort_65.java.forumservice.post.controller;

import cohort_65.java.forumservice.post.dto.DatePeriodDto;
import cohort_65.java.forumservice.post.dto.NewCommentDto;
import cohort_65.java.forumservice.post.dto.NewPostDto;
import cohort_65.java.forumservice.post.dto.PostDto;
import cohort_65.java.forumservice.post.service.PostService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@RestController
@RequestMapping("/forum")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;

    @PostMapping("/post/{author}")
    @PreAuthorize("#author == authentication.name")

    public PostDto addNewPost(@RequestBody NewPostDto newPostDto,
                              @PathVariable String author) {
        return postService.addNewPost(newPostDto, author);
    }

    @GetMapping("/post/{id}")
    @PreAuthorize("isAuthenticated()")
    public PostDto getPostById(@PathVariable String id) {
        return postService.getPostById(id);
    }

//    @PutMapping("/post/{id}/like")
//    public ResponseEntity<Void> likePost(@PathVariable String id) {
//        postService.likePost(id);
//        return ResponseEntity.noContent()
//                .build();
//    }

    @PutMapping("/post/{id}/like")
    @PreAuthorize("isAuthenticated()")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void likePost(@PathVariable String id) {
        postService.likePost(id);
    }

    @DeleteMapping("/post/{id}")
    @PreAuthorize("@postSecurity.isOwner(#id, authentication.name) or hasRole('MODER')")
    public PostDto deletePost(@PathVariable String id) {
        return postService.deletePostById(id);
    }

    @PutMapping("/post/{id}")
    @PreAuthorize("@postSecurity.isOwner(#id, authentication.name)")
    public PostDto updatePost(@PathVariable String id, @RequestBody NewPostDto newPostDto) {
        return postService.updatePostById(newPostDto, id);
    }

    @PutMapping("/post/{id}/comment/{user}")
    @PreAuthorize("#user == authentication.name")
    public PostDto addComment(@PathVariable String id,
                              @PathVariable String user, @RequestBody NewCommentDto newCommentDto) {
        return postService.addComment(id, user, newCommentDto);
    }

    @GetMapping("/posts/author/{author}")
    public Iterable<PostDto> getPostsByAuthor(@PathVariable String author) {
        return postService.getPostsByAuthor(author);
    }

    @PostMapping("/posts/tags")
    public Iterable<PostDto> getPostsByTags(@RequestBody Set<String> tags) {
        return postService.getPostsByTags(tags);
    }

    @PostMapping("/posts/period")
    public Iterable<PostDto> getPostsByPeriod(@RequestBody DatePeriodDto datePeriodDto) {
        return postService.getPostsByPeriod(datePeriodDto);
    }
}
