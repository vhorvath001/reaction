package org.reaction.engine.persistence.service.impl;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.reaction.common.contants.TaskEnum;
import org.reaction.engine.persistence.model.EventLifeEntity;
import org.reaction.engine.persistence.model.ExecutionFlowEntity;
import org.reaction.engine.persistence.model.TaskEntity;
import org.reaction.engine.persistence.repository.EventLifeEntityRepository;
import org.reaction.engine.service.PlaceholderVariableServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.test.context.junit4.SpringRunner;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.reaction.engine.service.PlaceholderVariableServiceImpl.PLACEHOLDER_NOT_FOUND;

@RunWith(SpringRunner.class)
public class PlaceholderVariableServiceImplTest {

    @Autowired
    private PlaceholderVariableServiceImpl uut;
    @Autowired
    private EventLifeEntityRepository mockedEventLifeEntityRepository;

    @Test
    public void testReplace_successful() {
        long eventLifeId = 78373;

        TaskEntity t4 = TaskEntity.builder().internalTask(TaskEnum.LOOP)
                                            .loopValueList1("ACME2,ACME32,ACME43")
                                            .loopSeparator1(",")
                                            .loopPlaceholderVar1("server")
                                            .loopValueList2("ACMEserver1,ACMEserver2,ACMEserver3")
                                            .loopSeparator2(",")
                                            .loopPlaceholderVar2("host").build();
        TaskEntity t3 = TaskEntity.builder().internalTask(TaskEnum.LOOP)
                                            .loopValueList1("almafa,kortefa,szilvafa")
                                            .loopSeparator1(",")
                                            .loopPlaceholderVar1("fak")
                                            .primaryTaskEntity(t4).build();
        TaskEntity t2 = TaskEntity.builder().internalTask(TaskEnum.COMMAND_USING_SSH)
                                            .host("##{server}##")
                                            .primaryTaskEntity(t3).build();
        EventLifeEntity ele1 = EventLifeEntity.builder().loopIndex(1)
                                                        .taskEntity(t2).build();
        when(mockedEventLifeEntityRepository.getOne(eventLifeId)).thenReturn(ele1);

        String replaced = uut.replace("##{server}##.##{host}##-##{fak}##", eventLifeId);

        assertEquals("ACME32.ACMEserver2-kortefa", replaced);
    }

    @Test
    public void testReplace_unsuccessful_noPlaceholderVar() {
        long eventLifeId = 78373;

        TaskEntity t4 = TaskEntity.builder().internalTask(TaskEnum.LOOP)
                .loopValueList1("ACME2,ACME32,ACME43")
                .loopSeparator1(",")
                .loopPlaceholderVar1("server")
                .executionFlowEntity(ExecutionFlowEntity.builder().build()).build();
        TaskEntity t3 = TaskEntity.builder().internalTask(TaskEnum.LOOP)
                .loopValueList1("almafa,kortefa,szilvafa")
                .loopSeparator1(",")
                .loopPlaceholderVar1("fak")
                .primaryTaskEntity(t4).build();
        TaskEntity t2 = TaskEntity.builder().internalTask(TaskEnum.COMMAND_USING_SSH)
                .host("##{server}##")
                .primaryTaskEntity(t3).build();
        EventLifeEntity ele1 = EventLifeEntity.builder().loopIndex(1)
                .taskEntity(t2).build();
        when(mockedEventLifeEntityRepository.getOne(eventLifeId)).thenReturn(ele1);

        String replaced = uut.replace("##{host}##", eventLifeId);

        assertEquals(PLACEHOLDER_NOT_FOUND, replaced);
    }

    @Configuration
    static class TestConfig {

        @Bean
        public PlaceholderVariableServiceImpl placeholderVariableServiceImpl() {
            return new PlaceholderVariableServiceImpl();
        }

        @Bean
        public EventLifeEntityRepository eventLifeEntityRepository() {
            return mock(EventLifeEntityRepository.class);
        }
    }

}