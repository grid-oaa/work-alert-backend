package com.workalert.backend.service.impl;

import com.workalert.backend.common.*;
import com.workalert.backend.domain.dto.AdminPostListItem;
import com.workalert.backend.domain.dto.PostCreateRequest;
import com.workalert.backend.domain.dto.PostDetailResponse;
import com.workalert.backend.domain.dto.PostListItem;
import com.workalert.backend.domain.dto.PostUpdateRequest;
import com.workalert.backend.domain.entity.Post;
import com.workalert.backend.domain.entity.User;
import com.workalert.backend.mapper.CommentMapper;
import com.workalert.backend.mapper.EvidenceMapper;
import com.workalert.backend.mapper.PostLikeMapper;
import com.workalert.backend.mapper.PostMapper;
import com.workalert.backend.mapper.PostShareMapper;
import com.workalert.backend.mapper.PostTagMapper;
import com.workalert.backend.mapper.UserMapper;
import com.workalert.backend.service.PostService;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PostServiceImpl implements PostService {
  private final PostMapper postMapper;
  private final PostTagMapper postTagMapper;
  private final EvidenceMapper evidenceMapper;
  private final UserMapper userMapper;
  private final PostLikeMapper postLikeMapper;
  private final PostShareMapper postShareMapper;
  private final CommentMapper commentMapper;

  @Value("${app.page.default-size:10}")
  private int defaultSize;

  public PostServiceImpl(PostMapper postMapper,
                         PostTagMapper postTagMapper,
                         EvidenceMapper evidenceMapper,
                         UserMapper userMapper,
                         PostLikeMapper postLikeMapper,
                         PostShareMapper postShareMapper,
                         CommentMapper commentMapper) {
    this.postMapper = postMapper;
    this.postTagMapper = postTagMapper;
    this.evidenceMapper = evidenceMapper;
    this.userMapper = userMapper;
    this.postLikeMapper = postLikeMapper;
    this.postShareMapper = postShareMapper;
    this.commentMapper = commentMapper;
  }

  /**
   * 创建帖子
   * 1. 检查图片数量是否超过限制
   * 2. 创建帖子实体并设置基本信息
   * 3. 保存帖子标签
   * 4. 更新帖子图片
   * 5. 返回新创建的帖子 ID
   *
   * @param userId 用户 ID
   * @param request 帖子创建请求
   * @return 帖子 ID
   */
  @Override
  @Transactional
  public Long createPost(Long userId, PostCreateRequest request) {
    // 检查图片数量是否超过限制
    List<Long> evidenceIds = request.getEvidenceIds();
    if (evidenceIds != null && evidenceIds.size() > 5) {
      throw new BusinessException(ErrorCode.TOO_MANY_IMAGES);
    }
    // 创建帖子实体并设置基本信息
    Post post = new Post();
    post.setUserId(userId);
    post.setCompanyName(request.getCompanyName());
    post.setTitle(request.getTitle());
    post.setContent(request.getContent());
    post.setAnonymous(Boolean.TRUE.equals(request.getAnonymous()) ? PostConstants.ANONYMOUS_YES : PostConstants.ANONYMOUS_NO);
    post.setStatus(PostConstants.STATUS_PENDING); // 初始状态为待审核
    postMapper.insert(post); // 插入帖子到数据库

    // 处理帖子标签
    if (request.getTagIds() != null && !request.getTagIds().isEmpty()) { // 如果有标签，则批量插入
      postTagMapper.insertBatch(post.getId(), request.getTagIds());
    }
    // 处理帖子图片
    if (evidenceIds != null && !evidenceIds.isEmpty()) { // 如果有图片，则批量插入
      evidenceMapper.insertBatch(post.getId(), request.getEvidenceIds());
    }
    return post.getId(); // 返回新创建的帖子 ID
  }

  /**
   * 获取帖子列表
   * @param keyword 关键字
   * @param page 页码
   * @param size 每页大小
   * @return 帖子列表
   */
  @Override
  public PageResult<PostListItem> listPosts(String keyword, int page, int size) {
    int pageSize = size > 0 ? size : defaultSize;
    int pageIndex = Math.max(page, 1);
    int offset = (pageIndex - 1) * pageSize;
    List<Post> posts = postMapper.listApproved(keyword, offset, pageSize);
    long total = postMapper.countApproved(keyword);
    // 将 Post 实体转换为 PostListItem DTO
    List<PostListItem> items = posts.stream().map(this::convertToPostListItem).collect(Collectors.toList());
    return new PageResult<>(items, pageIndex, pageSize, total);
  }

  /**
   * 获取帖子详情
   * @param postId 帖子 ID
   * @return 帖子详情
   */
  @Override
  public PostDetailResponse getPostDetail(Long postId) {
    Post post = postMapper.selectById(postId);
    if (post == null) {
      throw new BusinessException(ErrorCode.NOT_FOUND);
    }
    if (post.getStatus() == null || post.getStatus() !=  PostConstants.STATUS_APPROVED) {
      throw new BusinessException(ErrorCode.NOT_APPROVED);
    }
    // 将 Post 实体转换为 PostDetailResponse DTO
    return convertToPostDetailResponse(post);
  }

  /**
   * 将 Post 实体转换为 PostListItem DTO
   * @param post Post 实体
   * @return PostListItem DTO
   */
  private PostListItem convertToPostListItem(Post post) {
    PostListItem item = new PostListItem();
    item.setId(post.getId());
    item.setCompanyName(post.getCompanyName());
    item.setTitle(post.getTitle());
    item.setContent(post.getContent());
    item.setCreatedAt(post.getCreatedAt());
    item.setAnonymous(post.getAnonymous() != null && post.getAnonymous() == PostConstants.ANONYMOUS_YES);
    item.setTags(postTagMapper.listTagNamesByPostId(post.getId()));
    item.setEvidenceUrls(evidenceMapper.listUrlsByPostId(post.getId()));
    item.setLikeCount(postLikeMapper.countByPostId(post.getId()));
    item.setShareCount(postShareMapper.countByPostId(post.getId()));
    item.setCommentCount(commentMapper.countByPostId(post.getId()));
    item.setStatus(post.getStatus());
    if (Boolean.TRUE.equals(item.getAnonymous())) {
      item.setAuthorName("匿名用户");
      item.setAuthorAvatar("");
    } else {
      User user = userMapper.selectById(post.getUserId());
      if (user != null) {
        item.setAuthorName(user.getNickname());
        item.setAuthorAvatar(user.getAvatarUrl());
      }
    }
    return item;
  }

  /**
   * 将 Post 实体转换为 PostDetailResponse DTO
   * @param post Post 实体
   * @return PostDetailResponse DTO
   */
  private PostDetailResponse convertToPostDetailResponse(Post post) {
    PostDetailResponse response = new PostDetailResponse();
    response.setId(post.getId());
    response.setCompanyName(post.getCompanyName());
    response.setTitle(post.getTitle());
    response.setContent(post.getContent());
    response.setCreatedAt(post.getCreatedAt());
    response.setTags(postTagMapper.listTagNamesByPostId(post.getId()));
    response.setEvidenceUrls(evidenceMapper.listUrlsByPostId(post.getId()));
    response.setAnonymous(post.getAnonymous() != null && post.getAnonymous() == PostConstants.ANONYMOUS_YES);
    response.setLikeCount(postLikeMapper.countByPostId(post.getId()));
    response.setShareCount(postShareMapper.countByPostId(post.getId()));
    response.setCommentCount(commentMapper.countByPostId(post.getId()));
    Long userId = UserContext.getUserId();
    response.setLiked(userId != null && postLikeMapper.exists(post.getId(), userId));

    if (Boolean.TRUE.equals(response.getAnonymous())) {
      response.setAuthorName("匿名用户");
      response.setAuthorAvatar("");
    } else {
      User user = userMapper.selectById(post.getUserId());
      if (user != null) {
        response.setAuthorName(user.getNickname());
        response.setAuthorAvatar(user.getAvatarUrl());
      }
    }
    return response;
  }

  @Override
  public PageResult<AdminPostListItem> listPostsByStatus(Integer status, int page, int size) {
    int pageSize = size > 0 ? size : defaultSize;
    int pageIndex = Math.max(page, 1);
    int offset = (pageIndex - 1) * pageSize;
    List<Post> posts = postMapper.listByStatus(status, offset, pageSize);
    long total = postMapper.countByStatus(status);

    List<AdminPostListItem> items = posts.stream().map(post -> {
      AdminPostListItem item = new AdminPostListItem();
      item.setId(post.getId());
      item.setUserId(post.getUserId());
      item.setCompanyName(post.getCompanyName());
      item.setTitle(post.getTitle());
      item.setContent(post.getContent());
      item.setAnonymous(post.getAnonymous() != null && post.getAnonymous() == 1);
      item.setStatus(post.getStatus());
      item.setRejectReason(post.getRejectReason());
      item.setTags(postTagMapper.listTagNamesByPostId(post.getId()));
      item.setEvidenceUrls(evidenceMapper.listUrlsByPostId(post.getId()));
      item.setCreatedAt(post.getCreatedAt());
      User user = userMapper.selectById(post.getUserId());
      if (user != null) {
        item.setAuthorName(user.getNickname());
        item.setAuthorAvatar(user.getAvatarUrl());
      }
      return item;
    }).collect(Collectors.toList());

    return new PageResult<>(items, pageIndex, pageSize, total);
  }

  /**
   * 我的发布记录
   * @return 我的发布记录
   */
  @Override
  public PageResult<PostListItem> myPosts(String keyword, int page, int size, Integer status) {
    Long userId = UserContext.getUserId();
    int pageSize = size > 0 ? size : defaultSize;
    int pageIndex = Math.max(page, 1);
    int offset = (pageIndex - 1) * pageSize;
    List<Post> list = postMapper.selectMyPosts(userId, keyword, status, offset, size);
    long total = postMapper.countMyPosts(userId, keyword, status, offset, size);
    // 将 Post 实体转换为 PostListItem DTO
    List<PostListItem> items = list.stream().map(item -> {
      return convertToPostListItem(item);
    }).collect(Collectors.toList());
    return new PageResult<>(items, pageIndex, pageSize, total);
  }

  /**
   * 获取帖子详情
   * @param postId 帖子 ID
   * @return 帖子详情
   */
  @Override
  public PostDetailResponse getMyPostDetail(Long postId) {
    Long userId = UserContext.getUserId();
    Post post = postMapper.selectMyPost(postId, userId);
    if (post == null) {
      throw new BusinessException(ErrorCode.NOT_FOUND);
    }
    return convertToPostDetailResponse(post);
  }

  @Override
  @Transactional
  public void deletePost(Long userId, Long postId) {
    Post post = postMapper.selectById(postId);
    if (post == null) {
      throw new BusinessException(ErrorCode.NOT_FOUND);
    }
    if (!post.getUserId().equals(userId)) {
      throw new BusinessException(ErrorCode.FORBIDDEN);
    }
    // 物理删除
    postTagMapper.deleteByPostId(postId);
    evidenceMapper.deleteByPostId(postId);
    postLikeMapper.deleteByPostId(postId);
    postShareMapper.deleteByPostId(postId);
    commentMapper.deleteByPostId(postId);
    postMapper.deleteById(postId);
  }

  @Override
  @Transactional
  public void updatePost(Long userId, Long postId, PostUpdateRequest request) {
    Post post = postMapper.selectById(postId);
    if (post == null) {
      throw new BusinessException(ErrorCode.NOT_FOUND);
    }
    if (!post.getUserId().equals(userId)) {
      throw new BusinessException(ErrorCode.FORBIDDEN);
    }

    // 检查图片数量
    if (request.getEvidenceIds() != null && request.getEvidenceIds().size() > 5) {
      throw new BusinessException(ErrorCode.TOO_MANY_IMAGES);
    }

    // 更新基本信息
    post.setCompanyName(request.getCompanyName());
    post.setTitle(request.getTitle());
    post.setContent(request.getContent());
    post.setAnonymous(Boolean.TRUE.equals(request.getAnonymous()) ? PostConstants.ANONYMOUS_YES : PostConstants.ANONYMOUS_NO);
    post.setStatus(PostConstants.STATUS_PENDING); // 编辑后重置为待审核
    postMapper.update(post);

    // 更新标签（先删后加）
    postTagMapper.deleteByPostId(postId);
    if (request.getTagIds() != null && !request.getTagIds().isEmpty()) {
      postTagMapper.insertBatch(postId, request.getTagIds());
    }

    // 更新图片（先删后加）
    evidenceMapper.deleteByPostId(postId);
    if (request.getEvidenceIds() != null && !request.getEvidenceIds().isEmpty()) {
      evidenceMapper.insertBatch(postId, request.getEvidenceIds());
    }
  }
}
