package com.zaitec.tenisclub.infrastructure.out.persistence.mongo.mappers;

import com.zaitec.tenisclub.dominio.model.User;
import com.zaitec.tenisclub.infrastructure.out.persistence.mongo.document.UserDocument;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserDocument toDocument(User user);
    User toDomain(UserDocument document);
}
