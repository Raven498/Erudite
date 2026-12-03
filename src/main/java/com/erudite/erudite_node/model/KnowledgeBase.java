package com.erudite.erudite_node.model;

import com.erudite.erudite_node.model.Environment;
import com.erudite.erudite_node.service.Agent;
import org.springframework.boot.autoconfigure.couchbase.CouchbaseProperties;

import java.util.*;

public class KnowledgeBase {
    private Map<UUID, Environment> env_set = new HashMap<>();

    public void addEnv(UUID uuid, Environment env) {
        env_set.putIfAbsent(uuid, env);
    }
    public Environment getEnv(UUID uuid){
        return env_set.getOrDefault(uuid, new Environment());
    }

    public Map<UUID, Environment> getEnvSet() {
        return env_set;
    }

    public void setEnvSet(Map<UUID, Environment> env_set){
        this.env_set = env_set;
    }
    public void setEnvSet(List<Environment> env_set){

    }

    public int getSize() {
        int size = 0;
        for (UUID uuid : env_set.keySet()) {
            size += env_set.get(uuid).getKnowledge().size();
        }
        return size;
    }

    public String toString(){
        return getEnvSet().toString();
    }

}