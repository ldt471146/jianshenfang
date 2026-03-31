package com.gym.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gym.dto.announcement.AnnouncementSaveRequest;
import com.gym.entity.AnnouncementEntity;
import com.gym.exception.BusinessException;
import com.gym.mapper.AnnouncementMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AnnouncementService {

    private final AnnouncementMapper announcementMapper;

    public AnnouncementService(AnnouncementMapper announcementMapper) {
        this.announcementMapper = announcementMapper;
    }

    public List<AnnouncementEntity> listAll() {
        return announcementMapper.selectList(buildOrderedWrapper());
    }

    public List<AnnouncementEntity> listAll(String keyword) {
        LambdaQueryWrapper<AnnouncementEntity> wrapper = buildOrderedWrapper();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(item -> item.like(AnnouncementEntity::getTitle, keyword)
                    .or()
                    .like(AnnouncementEntity::getContent, keyword));
        }
        return announcementMapper.selectList(wrapper);
    }

    public List<AnnouncementEntity> listLatest() {
        return announcementMapper.selectList(buildOrderedWrapper().last("limit 5"));
    }

    public void save(AnnouncementSaveRequest request) {
        if (request.getId() == null) {
            AnnouncementEntity entity = new AnnouncementEntity();
            entity.setTitle(request.getTitle());
            entity.setContent(request.getContent());
            entity.setPinned(Boolean.TRUE.equals(request.getPinned()));
            entity.setPublishedAt(LocalDateTime.now());
            entity.setCreatedAt(LocalDateTime.now());
            entity.setUpdatedAt(LocalDateTime.now());
            announcementMapper.insert(entity);
            return;
        }
        AnnouncementEntity entity = announcementMapper.selectById(request.getId());
        if (entity == null) {
            throw new BusinessException(404, "公告不存在");
        }
        entity.setTitle(request.getTitle());
        entity.setContent(request.getContent());
        entity.setPinned(Boolean.TRUE.equals(request.getPinned()));
        entity.setUpdatedAt(LocalDateTime.now());
        announcementMapper.updateById(entity);
    }

    public void delete(Long id) {
        announcementMapper.deleteById(id);
    }

    private LambdaQueryWrapper<AnnouncementEntity> buildOrderedWrapper() {
        return new LambdaQueryWrapper<AnnouncementEntity>()
                .orderByDesc(AnnouncementEntity::getPinned)
                .orderByDesc(AnnouncementEntity::getPublishedAt);
    }
}
