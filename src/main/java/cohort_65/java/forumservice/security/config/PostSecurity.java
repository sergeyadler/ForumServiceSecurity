package cohort_65.java.forumservice.security.config;

import cohort_65.java.forumservice.post.dao.PostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PostSecurity {
final PostRepository postRepository;

public boolean isOwner(String postId,String username){
    return postRepository.findById(postId)
            .map(post -> post.getAuthor().equals(username))
            .orElse(false);
}

}
