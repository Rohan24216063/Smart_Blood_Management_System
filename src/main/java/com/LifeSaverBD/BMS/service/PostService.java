package com.LifeSaverBD.BMS.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.LifeSaverBD.BMS.entity.Comment;
import com.LifeSaverBD.BMS.entity.Hospital;
import com.LifeSaverBD.BMS.entity.Organization;
import com.LifeSaverBD.BMS.entity.Post;
import com.LifeSaverBD.BMS.entity.PostLike;
import com.LifeSaverBD.BMS.entity.PostReaction;
import com.LifeSaverBD.BMS.entity.PostShare;
import com.LifeSaverBD.BMS.entity.User;
import com.LifeSaverBD.BMS.repository.CommentRepository;
import com.LifeSaverBD.BMS.repository.HospitalRepository;
import com.LifeSaverBD.BMS.repository.OrganizationRepository;
import com.LifeSaverBD.BMS.repository.PostLikeRepository;
import com.LifeSaverBD.BMS.repository.PostReactionRepository;
import com.LifeSaverBD.BMS.repository.PostRepository;
import com.LifeSaverBD.BMS.repository.PostShareRepository;
import com.LifeSaverBD.BMS.repository.UserRepository;

@Service
public class PostService {

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private PostLikeRepository postLikeRepository;

    @Autowired
    private PostReactionRepository postReactionRepository;

    @Autowired
    private PostShareRepository postShareRepository;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private HospitalRepository hospitalRepository;

    @Autowired
    private OrganizationRepository organizationRepository;

    // Create a new post
    @Transactional
    public Post createPost(Post post) {
        return postRepository.save(post);
    }

    // Get all posts
    public List<Post> getAllPosts() {
        return postRepository.findAllByOrderByCreatedAtDesc();
    }

    // Get post by ID
    public Optional<Post> getPostById(Long id) {
        return postRepository.findById(id);
    }

    // Get post by ID (direct return, null if not found)
    public Post getPostByIdDirect(Long id) {
        return postRepository.findById(id).orElse(null);
    }

    // Get posts by type (filter)
    public List<Post> getPostsByType(String type) {
        if ("urgent".equals(type)) {
            return postRepository.findByIsUrgentTrueOrderByCreatedAtDesc();
        } else if ("hospitals".equals(type)) {
            return postRepository.findByPostTypeOrderByCreatedAtDesc("hospital");
        } else if ("organizations".equals(type)) {
            return postRepository.findByPostTypeOrderByCreatedAtDesc("organization");
        } else if ("nearby".equals(type)) {
            // TODO: Implement location-based filtering
            return postRepository.findAllByOrderByCreatedAtDesc();
        } else {
            return postRepository.findAllByOrderByCreatedAtDesc();
        }
    }

    // Get posts by user
    public List<Post> getPostsByUser(Long userId) {
        Optional<User> user = userRepository.findById(userId);
        return user.map(value -> postRepository.findByUserOrderByCreatedAtDesc(value))
                .orElse(List.of());
    }

    // Update post
    @Transactional
    public Post updatePost(Post post) {
        return postRepository.save(post);
    }

    // Save post (alias for updatePost - works for both create and update)
    @Transactional
    public Post savePost(Post post) {
        return postRepository.save(post);
    }

    // Delete post
    @Transactional
    public void deletePost(Long id) {
        Optional<Post> postOpt = postRepository.findById(id);
        if (postOpt.isPresent()) {
            Post post = postOpt.get();

            // Delete all related comments first
            List<Comment> comments = commentRepository.findByPost(post);
            commentRepository.deleteAll(comments);

            // Delete all related likes/reactions
            List<PostLike> likes = postLikeRepository.findByPost(post);
            postLikeRepository.deleteAll(likes);

            // Now delete the post
            postRepository.delete(post);
        }
    }

    // Toggle like on a post
    @Transactional
    public boolean toggleLike(Long postId, Long userId, String accountType) {
        Optional<Post> postOpt = postRepository.findById(postId);
        if (postOpt.isEmpty()) {
            return false;
        }

        Post post = postOpt.get();
        boolean liked = false;

        if ("USER".equals(accountType)) {
            Optional<User> userOpt = userRepository.findById(userId);
            if (userOpt.isPresent()) {
                User user = userOpt.get();
                Optional<PostLike> existingLike = postLikeRepository.findByPostAndUser(post, user);

                if (existingLike.isPresent()) {
                    // Unlike
                    postLikeRepository.deleteByPostAndUser(post, user);
                    post.setLikesCount(post.getLikesCount() - 1);
                    liked = false;
                } else {
                    // Like
                    PostLike newLike = new PostLike();
                    newLike.setPost(post);
                    newLike.setUser(user);
                    postLikeRepository.save(newLike);
                    post.setLikesCount(post.getLikesCount() + 1);
                    liked = true;
                }
                postRepository.save(post);
            }
        } else if ("HOSPITAL".equals(accountType)) {
            Optional<Hospital> hospitalOpt = hospitalRepository.findById(userId);
            if (hospitalOpt.isPresent()) {
                Hospital hospital = hospitalOpt.get();
                Optional<PostLike> existingLike = postLikeRepository.findByPostAndHospital(post, hospital);

                if (existingLike.isPresent()) {
                    postLikeRepository.deleteByPostAndHospital(post, hospital);
                    post.setLikesCount(post.getLikesCount() - 1);
                    liked = false;
                } else {
                    PostLike newLike = new PostLike();
                    newLike.setPost(post);
                    newLike.setHospital(hospital);
                    postLikeRepository.save(newLike);
                    post.setLikesCount(post.getLikesCount() + 1);
                    liked = true;
                }
                postRepository.save(post);
            }
        } else if ("ORGANIZATION".equals(accountType)) {
            Optional<Organization> orgOpt = organizationRepository.findById(userId);
            if (orgOpt.isPresent()) {
                Organization org = orgOpt.get();
                Optional<PostLike> existingLike = postLikeRepository.findByPostAndOrganization(post, org);

                if (existingLike.isPresent()) {
                    postLikeRepository.deleteByPostAndOrganization(post, org);
                    post.setLikesCount(post.getLikesCount() - 1);
                    liked = false;
                } else {
                    PostLike newLike = new PostLike();
                    newLike.setPost(post);
                    newLike.setOrganization(org);
                    postLikeRepository.save(newLike);
                    post.setLikesCount(post.getLikesCount() + 1);
                    liked = true;
                }
                postRepository.save(post);
            }
        }

        return liked;
    }

    // Add comment to a post
    @Transactional
    public Comment addComment(Long postId, String content, Long userId, String accountType) {
        Optional<Post> postOpt = postRepository.findById(postId);
        if (postOpt.isEmpty()) {
            return null;
        }

        Post post = postOpt.get();
        Comment comment = new Comment();
        comment.setPost(post);
        comment.setContent(content);

        if ("USER".equals(accountType)) {
            Optional<User> userOpt = userRepository.findById(userId);
            userOpt.ifPresent(comment::setUser);
        } else if ("HOSPITAL".equals(accountType)) {
            Optional<Hospital> hospitalOpt = hospitalRepository.findById(userId);
            hospitalOpt.ifPresent(comment::setHospital);
        } else if ("ORGANIZATION".equals(accountType)) {
            Optional<Organization> orgOpt = organizationRepository.findById(userId);
            orgOpt.ifPresent(comment::setOrganization);
        }

        Comment savedComment = commentRepository.save(comment);

        // Update comment count
        post.setCommentsCount(post.getCommentsCount() + 1);
        postRepository.save(post);

        return savedComment;
    }

    // Get comments for a post
    public List<Comment> getComments(Long postId) {
        Optional<Post> postOpt = postRepository.findById(postId);
        return postOpt.map(commentRepository::findByPostOrderByCreatedAtDesc)
                .orElse(List.of());
    }

    // Check if current user liked a post
    public boolean isLikedByUser(Long postId, Long userId, String accountType) {
        Optional<Post> postOpt = postRepository.findById(postId);
        if (postOpt.isEmpty()) {
            return false;
        }

        Post post = postOpt.get();

        if ("USER".equals(accountType)) {
            Optional<User> userOpt = userRepository.findById(userId);
            return userOpt.isPresent()
                    && postLikeRepository.findByPostAndUser(post, userOpt.get()).isPresent();
        } else if ("HOSPITAL".equals(accountType)) {
            Optional<Hospital> hospitalOpt = hospitalRepository.findById(userId);
            return hospitalOpt.isPresent()
                    && postLikeRepository.findByPostAndHospital(post, hospitalOpt.get()).isPresent();
        } else if ("ORGANIZATION".equals(accountType)) {
            Optional<Organization> orgOpt = organizationRepository.findById(userId);
            return orgOpt.isPresent()
                    && postLikeRepository.findByPostAndOrganization(post, orgOpt.get()).isPresent();
        }

        return false;
    }

    // ========== NEW REACTION METHODS ==========
    /**
     * Toggle reaction on a post
     *
     * @return reactionType if added, null if removed
     */
    @Transactional
    public String toggleReaction(Long postId, Long userId, PostReaction.ReactionType reactionType) {
        Optional<Post> postOpt = postRepository.findById(postId);
        Optional<User> userOpt = userRepository.findById(userId);

        if (postOpt.isEmpty() || userOpt.isEmpty()) {
            return null;
        }

        Post post = postOpt.get();
        User user = userOpt.get();

        Optional<PostReaction> existingReaction = postReactionRepository.findByPostAndUser(post, user);

        if (existingReaction.isPresent()) {
            PostReaction reaction = existingReaction.get();

            if (reaction.getReactionType() == reactionType) {
                // Remove reaction if same type
                postReactionRepository.delete(reaction);
                post.setLikesCount(Math.max(0, post.getLikesCount() - 1));
                postRepository.save(post);
                return null;
            } else {
                // Change reaction type
                reaction.setReactionType(reactionType);
                postReactionRepository.save(reaction);
                return reactionType.name();
            }
        } else {
            // Add new reaction
            PostReaction newReaction = new PostReaction(post, user, reactionType);
            postReactionRepository.save(newReaction);
            post.setLikesCount(post.getLikesCount() + 1);
            postRepository.save(post);

            // Send notification to post owner
            if (!post.getUser().getId().equals(userId)) {
                notificationService.createNotification(
                        post.getUser().getId(),
                        "USER",
                        user.getName() + " reacted to your post",
                        "/user/newsfeed?postId=" + postId
                );
            }

            return reactionType.name();
        }
    }

    /**
     * Get user's reaction to a post
     */
    public PostReaction.ReactionType getUserReaction(Long postId, Long userId) {
        Optional<Post> postOpt = postRepository.findById(postId);
        Optional<User> userOpt = userRepository.findById(userId);

        if (postOpt.isEmpty() || userOpt.isEmpty()) {
            return null;
        }

        Optional<PostReaction> reaction = postReactionRepository.findByPostAndUser(postOpt.get(), userOpt.get());
        return reaction.map(PostReaction::getReactionType).orElse(null);
    }

    /**
     * Get all reactions for a post
     */
    public List<PostReaction> getPostReactions(Long postId) {
        Optional<Post> postOpt = postRepository.findById(postId);
        return postOpt.map(postReactionRepository::findByPost).orElse(List.of());
    }

    // ========== COMMENT METHODS (Enhanced) ==========
    /**
     * Add comment with notification
     */
    @Transactional
    public Comment addCommentWithNotification(Long postId, String content, Long userId) {
        Optional<Post> postOpt = postRepository.findById(postId);
        Optional<User> userOpt = userRepository.findById(userId);

        if (postOpt.isEmpty() || userOpt.isEmpty()) {
            return null;
        }

        Post post = postOpt.get();
        User user = userOpt.get();

        Comment comment = new Comment(content, post, user);
        Comment savedComment = commentRepository.save(comment);

        // Update comment count
        post.setCommentsCount(post.getCommentsCount() + 1);
        postRepository.save(post);

        // Send notification to post owner
        if (!post.getUser().getId().equals(userId)) {
            notificationService.createNotification(
                    post.getUser().getId(),
                    "USER",
                    user.getName() + " commented on your post: " + content.substring(0, Math.min(50, content.length())),
                    "/user/newsfeed?postId=" + postId
            );
        }

        return savedComment;
    }

    // ========== SHARE METHODS ==========
    /**
     * Share a post
     */
    @Transactional
    public PostShare sharePost(Long postId, Long userId, String shareMessage) {
        Optional<Post> postOpt = postRepository.findById(postId);
        Optional<User> userOpt = userRepository.findById(userId);

        if (postOpt.isEmpty() || userOpt.isEmpty()) {
            return null;
        }

        Post post = postOpt.get();
        User user = userOpt.get();

        // Check if already shared by this user
        Optional<PostShare> existingShare = postShareRepository.findByOriginalPostAndSharedByUser(post, user);
        if (existingShare.isPresent()) {
            return existingShare.get(); // Already shared
        }

        // Create share
        PostShare share = new PostShare(post, user, shareMessage);
        PostShare savedShare = postShareRepository.save(share);

        // Update shares count
        post.setSharesCount(post.getSharesCount() + 1);
        postRepository.save(post);

        // Send notification to post owner
        if (!post.getUser().getId().equals(userId)) {
            notificationService.createNotification(
                    post.getUser().getId(),
                    "USER",
                    user.getName() + " shared your post",
                    "/user/newsfeed?postId=" + postId
            );
        }

        return savedShare;
    }

    /**
     * Get all shares for a post
     */
    public List<PostShare> getPostShares(Long postId) {
        Optional<Post> postOpt = postRepository.findById(postId);
        return postOpt.map(postShareRepository::findByOriginalPost).orElse(List.of());
    }

    /**
     * Get all posts shared by a user
     */
    public List<PostShare> getUserSharedPosts(Long userId) {
        Optional<User> userOpt = userRepository.findById(userId);
        return userOpt.map(postShareRepository::findBySharedByUserOrderBySharedAtDesc).orElse(List.of());
    }

    /**
     * Check if user has shared a post
     */
    public boolean hasUserSharedPost(Long postId, Long userId) {
        Optional<Post> postOpt = postRepository.findById(postId);
        Optional<User> userOpt = userRepository.findById(userId);

        if (postOpt.isEmpty() || userOpt.isEmpty()) {
            return false;
        }

        return postShareRepository.findByOriginalPostAndSharedByUser(postOpt.get(), userOpt.get()).isPresent();
    }
}
