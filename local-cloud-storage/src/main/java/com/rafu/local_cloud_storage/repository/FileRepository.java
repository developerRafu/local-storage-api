package com.rafu.local_cloud_storage.repository;

import com.rafu.local_cloud_storage.domain.File;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FileRepository extends MongoRepository<File, String> {
}
