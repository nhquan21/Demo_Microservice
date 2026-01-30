package org.example.demoday1.category.application;

import lombok.RequiredArgsConstructor;
import org.example.demoday1.category.application.dto.CategoryRequest;
import org.example.demoday1.category.application.dto.CategoryResponse;
import org.example.demoday1.category.domain.Category;
import org.example.demoday1.category.mapper.CategoryMapper;
import org.example.demoday1.category.repository.JpaCategoryRepository;
import org.example.demoday1.infrastructure.exception.UserNotFoundException;
import org.example.demoday1.sharedkernel.service.AwsS3Service;
import org.example.demoday1.sharedkernel.service.Response;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RequiredArgsConstructor
@Service
public class CategoryService {

    private final JpaCategoryRepository jpaCategoryRepository;
    private final CategoryMapper categoryMapper;
    private final AwsS3Service awsS3Service;
    @Transactional(readOnly = true)
    public Response<List<CategoryResponse>> getAll() {
        List<CategoryResponse> categories = jpaCategoryRepository.findAll()
                .stream().
                map(categoryMapper::categoryToCategoryResponse).toList();
        return Response.success(categories);
    }

    @Transactional(readOnly = true)
    public Response<CategoryResponse> getCategoryById(UUID id) {
        return jpaCategoryRepository.findByPublicId(id)
                .map(categoryMapper::categoryToCategoryResponse)
                .map(Response::success)
                .orElseGet(() -> Response.badRequest("Category không tồn tại id: "+id));
    }

    @Transactional
    public Response<CategoryResponse> addCategory(String name,Boolean status,
                                                  MultipartFile photo) {
        try {
            if (jpaCategoryRepository.findByName(name).isPresent()) {
                return Response.badRequest("Category đã tồn tại: " + name);
            }

            // Nếu có ảnh thì upload
            if (photo == null || photo.isEmpty()) {
                throw new IllegalArgumentException("Photo is required.");
            }
            String logo = awsS3Service.saveImageToS3(photo);
            CategoryRequest categoryRequest = new CategoryRequest(name,status,logo);
            Category category = categoryMapper.categoryRequestToCategory(categoryRequest);
            Category savedCategory = jpaCategoryRepository.save(category);

            CategoryResponse categoryResponse =
                    categoryMapper.categoryToCategoryResponse(savedCategory);

            return Response.success(categoryResponse);

        } catch (Exception e) {
            return Response.badRequest(e.getMessage());
        }
    }


    @Transactional
    public Response<CategoryResponse> updateCategory(Category category,UUID publicId){
        try {
            Optional<Category> existingCategory = jpaCategoryRepository.findByPublicId(publicId);
            if (existingCategory.isEmpty()) {
                throw new UserNotFoundException("Category không tồn tại");
            }
            Category updatedCategory = existingCategory.get();
            if(category.getName() != null && !category.getName().isEmpty()){
                updatedCategory.setName(category.getName());
            }
            jpaCategoryRepository.save(updatedCategory);
            CategoryResponse categoryResponse = categoryMapper.categoryToCategoryResponse(updatedCategory);
            return Response.success(categoryResponse);
        }catch (Exception e){
            return Response.badRequest(e.getMessage());
        }
    }
    @Transactional
    public Response<Void> deleteCategory(UUID publicId){
        try {
            Optional<Category> existingCategory = jpaCategoryRepository.findByPublicId(publicId);
            if (existingCategory.isEmpty()) {
                return Response.badRequest("User không tồn tại id: "+publicId);
            }
            jpaCategoryRepository.deleteByPublicId(publicId);
            return Response.success(null);
        }catch (Exception e){
            return Response.badRequest(e.getMessage());
        }
    }
}
