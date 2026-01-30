package org.example.demoday1.category.application.dto;

import java.util.UUID;

public record CategoryResponse (String name, UUID publicId,Boolean status,String logo){
}
