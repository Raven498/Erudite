package com.erudite.erudite_node.management;

import com.erudite.erudite_node.model.*;
import com.erudite.erudite_node.service.Agent;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;


/*
Contains custom unit tests to verify all management functionality
 */
public class InterfaceSimulator {

    private static final int TKB_ENV_SIZE = 5;
    private static final int TRUE_ENV_MIN_SIZE = 50;
    private static final int TRUE_ENV_MAX_SIZE = 150;

    private static final int CONCEPT_MAX = 20;
    private static final int CONCEPT_MIN = 1;
    private static final int INSTANCE_MAX = (TRUE_ENV_MAX_SIZE - CONCEPT_MAX);
    //private static final int INSTANCE_MIN = (TRUE_ENV_MIN_SIZE - CONCEPT_MIN);

    /*
    Inits TKB with envs filled with random initial distributions of concepts and instances
     */
    public static void initTKB(KnowledgeBase tkb) {
        Random env_random = new Random();
        Random knowledge_random = new Random();
        for (int i = 0; i < TKB_ENV_SIZE; i++) {
            Environment true_env = new Environment();
            tkb.addEnv(UUID.randomUUID(), true_env);
            int instance_num = 0;
            int concept_num = 0;
            for (int j = 0; j < (env_random.nextInt(TRUE_ENV_MAX_SIZE - TRUE_ENV_MIN_SIZE) + TRUE_ENV_MIN_SIZE); j++) {
                if (concept_num == CONCEPT_MAX) {
                    true_env.addKnowledge(generateKnowledge(Agent.KClasses.INSTANCE));
                }
                else if (instance_num == INSTANCE_MAX){
                    true_env.addKnowledge(generateKnowledge(Agent.KClasses.CONCEPT));
                }
                else {
                    if (knowledge_random.nextInt(10) <= 4) {
                        true_env.addKnowledge(generateKnowledge(Agent.KClasses.INSTANCE));
                        instance_num += 1;
                    } else {
                        true_env.addKnowledge(generateKnowledge(Agent.KClasses.CONCEPT));
                        concept_num += 1;
                    }
                }
            }
        }
    }

    public static Knowledge generateKnowledge(Agent.KClasses kType){
        switch(kType){
            case Agent.KClasses.INSTANCE:
                return new Instance();
            case Agent.KClasses.CONCEPT:
                return new Concept("", "", Agent.KClasses.CONCEPT, new ArrayList<>(), new ArrayList<>());
            default:
                return null;
        }
    }

    // Test for expansion - construct new true env, pass to Director, verify distribution levels
    public static Environment getEnv(){
        Environment environment = new Environment();
        Random random = new Random();
        // For each k type, generate random number of knowledge (below 10)
        for(Agent.KClasses k : Agent.KClasses.values()){
            for(int i = 0; i < random.nextInt(11); i++){
                environment.addKnowledge(generateKnowledge(k));
            }
        }
        return environment;
    }

/*
    // Focus --> explore
    public static List<Knowledge> getDelta(){

    }
 */
/*
    // Focus --> interact
    public static List<Knowledge> getDelta(){

    }\

 */
}
