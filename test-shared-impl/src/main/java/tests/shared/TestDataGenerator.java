/*
 *     ___
 *     │   ╲                 _
 *     │    ╲ ___ _ __  __ _(_)_ _
 *     |     ╲ _ ╲ '  ╲╱ _` │ │ ' ╲
 *     |_____╱___╱_│_│_╲__,_│_│_||_|
 *     │ │  (_)╱ _│___ __ _  _ __│ |___ ___
 *     │ │__│ │  _╱ -_) _│ ││ ╱ _│ ╱ -_|_-<
 *     │____│_│_│ ╲___╲__│╲_, ╲__│_╲___╱__╱
 *                      |__╱
 *
 *  Copyright 2019-2024 the original author or authors.
 *
 *  Licensed under the Apache License, Version 2.0 (the "License");
 *  you may not use this file except in compliance with the License.
 *  You may obtain a copy of the License at
 *
 *       https://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *  limitations under the License.
 */

package tests.shared;

import tests.shared.complete.ecommerce.order.PromoCodeBv3;
import tests.shared.complete.ecommerce.order.ArticleIdBv3;
import tests.shared.complete.ecommerce.order.OrderCommentBv3;
import tests.shared.complete.ecommerce.order.OrderCommentIdBv3;
import tests.shared.complete.ecommerce.order.OrderItemBv3;
import tests.shared.complete.ecommerce.order.OrderItemIdBv3;
import tests.shared.complete.ecommerce.order.OrderStatusBv3;
import tests.shared.complete.ecommerce.order.OrderStatusCodeEnumBv3;
import tests.shared.complete.ecommerce.order.OrderStatusIdBv3;
import tests.shared.complete.ecommerce.order.OrderBv3;
import tests.shared.complete.ecommerce.order.OrderIdBv3;
import tests.shared.complete.ecommerce.order.CustomerNumberBv3;
import tests.shared.complete.ecommerce.order.DeliveryAddressBv3;
import tests.shared.complete.ecommerce.order.DeliveryAddressIdBv3;
import tests.shared.complete.ecommerce.order.PriceBv3;
import tests.shared.complete.ecommerce.order.CurrencyEnumBv3;
import tests.shared.persistence.domain.oneToManyIdentityEnum.EntityIdEnumList;
import tests.shared.persistence.domain.oneToManyIdentityEnum.MyId;
import tests.shared.persistence.domain.oneToManyIdentityEnum.RootIdEnumList;
import tests.shared.persistence.domain.oneToManyIdentityEnum.RootIdEnumListId;
import tests.shared.persistence.domain.oneToManyIdentityEnum.ValueWithLists;
import tests.shared.persistence.domain.complex.TestEntity1;
import tests.shared.persistence.domain.complex.TestEntity1Id;
import tests.shared.persistence.domain.complex.TestEntity2;
import tests.shared.persistence.domain.complex.TestEntity2Id;
import tests.shared.persistence.domain.complex.TestEntity3;
import tests.shared.persistence.domain.complex.TestEntity3Id;
import tests.shared.persistence.domain.complex.TestEntity4;
import tests.shared.persistence.domain.complex.TestEntity4Id;
import tests.shared.persistence.domain.complex.TestEntity5;
import tests.shared.persistence.domain.complex.TestEntity5Id;
import tests.shared.persistence.domain.complex.TestEntity6;
import tests.shared.persistence.domain.complex.TestEntity6Id;
import tests.shared.persistence.domain.complex.TestRoot;
import tests.shared.persistence.domain.complex.TestRootId;
import tests.shared.persistence.domain.hierarchical.TestRootHierarchical;
import tests.shared.persistence.domain.hierarchical.TestRootHierarchicalId;
import tests.shared.persistence.domain.hierarchicalBackRef.TestRootHierarchicalBackref;
import tests.shared.persistence.domain.hierarchicalBackRef.TestRootHierarchicalBackrefId;
import tests.shared.persistence.domain.ignoring.TestRootSimpleIgnoring;
import tests.shared.persistence.domain.ignoring.TestRootSimpleIgnoringId;
import tests.shared.persistence.domain.manyToManyWithJoinEntity.TestEntityManyToManyA;
import tests.shared.persistence.domain.manyToManyWithJoinEntity.TestEntityManyToManyAId;
import tests.shared.persistence.domain.manyToManyWithJoinEntity.TestEntityManyToManyB;
import tests.shared.persistence.domain.manyToManyWithJoinEntity.TestEntityManyToManyBId;
import tests.shared.persistence.domain.manyToManyWithJoinEntity.TestEntityManyToManyJoin;
import tests.shared.persistence.domain.manyToManyWithJoinEntity.TestEntityManyToManyJoinId;
import tests.shared.persistence.domain.manyToManyWithJoinEntity.TestRootManyToMany;
import tests.shared.persistence.domain.manyToManyWithJoinEntity.TestRootManyToManyId;
import tests.shared.persistence.domain.multilevelvo.ThreeLevelVo;
import tests.shared.persistence.domain.multilevelvo.ThreeLevelVoLevelThree;
import tests.shared.persistence.domain.multilevelvo.ThreeLevelVoLevelTwo;
import tests.shared.persistence.domain.multilevelvo.VoAggregateThreeLevel;
import tests.shared.persistence.domain.multilevelvo.VoAggregateThreeLevelId;
import tests.shared.persistence.domain.oneToMany.TestEntityOneToMany;
import tests.shared.persistence.domain.oneToMany.TestEntityOneToManyId;
import tests.shared.persistence.domain.oneToMany.TestRootOneToMany;
import tests.shared.persistence.domain.oneToMany.TestRootOneToManyId;
import tests.shared.persistence.domain.oneToOneFollowingFK.TestEntityOneToOneFollowing;
import tests.shared.persistence.domain.oneToOneFollowingFK.TestEntityOneToOneFollowingId;
import tests.shared.persistence.domain.oneToOneFollowingFK.TestRootOneToOneFollowing;
import tests.shared.persistence.domain.oneToOneFollowingFK.TestRootOneToOneFollowingId;
import tests.shared.persistence.domain.oneToOneFollowingLeadingFK.TestEntityAOneToOneFollowingLeading;
import tests.shared.persistence.domain.oneToOneFollowingLeadingFK.TestEntityAOneToOneFollowingLeadingId;
import tests.shared.persistence.domain.oneToOneFollowingLeadingFK.TestEntityBOneToOneFollowingLeading;
import tests.shared.persistence.domain.oneToOneFollowingLeadingFK.TestEntityBOneToOneFollowingLeadingId;
import tests.shared.persistence.domain.oneToOneFollowingLeadingFK.TestRootOneToOneFollowingLeading;
import tests.shared.persistence.domain.oneToOneFollowingLeadingFK.TestRootOneToOneFollowingLeadingId;
import tests.shared.persistence.domain.oneToOneLeadingFK.TestEntityOneToOneLeading;
import tests.shared.persistence.domain.oneToOneLeadingFK.TestEntityOneToOneLeadingId;
import tests.shared.persistence.domain.oneToOneLeadingFK.TestRootOneToOneLeading;
import tests.shared.persistence.domain.oneToOneLeadingFK.TestRootOneToOneLeadingId;
import tests.shared.persistence.domain.oneToOneVoDedicatedTable.TestRootOneToOneVoDedicated;
import tests.shared.persistence.domain.oneToOneVoDedicatedTable.TestRootOneToOneVoDedicatedId;
import tests.shared.persistence.domain.oneToOneVoDedicatedTable.VoDedicated;
import tests.shared.persistence.domain.optional.MyComplexValueObject;
import tests.shared.persistence.domain.optional.MySimpleValueObject;
import tests.shared.persistence.domain.optional.OptionalAggregate;
import tests.shared.persistence.domain.optional.OptionalAggregateId;
import tests.shared.persistence.domain.optional.OptionalEntity;
import tests.shared.persistence.domain.optional.OptionalEntityId;
import tests.shared.persistence.domain.optional.RefAgg;
import tests.shared.persistence.domain.optional.RefAggId;
import tests.shared.persistence.domain.optional.RefValueObject;
import tests.shared.persistence.domain.records.RecordTest;
import tests.shared.persistence.domain.records.RecordTestId;
import tests.shared.persistence.domain.records.RecordVo;
import tests.shared.persistence.domain.simple.TestRootSimple;
import tests.shared.persistence.domain.simple.TestRootSimpleId;
import tests.shared.persistence.domain.simpleUuid.TestRootSimpleUuid;
import tests.shared.persistence.domain.simpleUuid.TestRootSimpleUuidId;
import tests.shared.persistence.domain.temporal.TestRootTemporal;
import tests.shared.persistence.domain.temporal.TestRootTemporalId;
import tests.shared.persistence.domain.tree.TreeNode;
import tests.shared.persistence.domain.tree.TreeNodeId;
import tests.shared.persistence.domain.tree.TreeRoot;
import tests.shared.persistence.domain.tree.TreeRootId;
import tests.shared.persistence.domain.uuid.TestRootUuid;
import tests.shared.persistence.domain.uuid.TestVoUuid;
import tests.shared.persistence.domain.valueobjectAutoMapping.AutoMappedComplexVo;
import tests.shared.persistence.domain.valueobjectAutoMapping.AutoMappedSimpleVo;
import tests.shared.persistence.domain.valueobjectAutoMapping.AutoMappedSimpleVoOneToMany;
import tests.shared.persistence.domain.valueobjectAutoMapping.AutoMappedSimpleVoOneToMany2;
import tests.shared.persistence.domain.valueobjectAutoMapping.AutoMappedSimpleVoOneToMany3;
import tests.shared.persistence.domain.valueobjectAutoMapping.AutoMappedVoAggregateRoot;
import tests.shared.persistence.domain.valueobjectAutoMapping.AutoMappedVoAggregateRootId;
import tests.shared.persistence.domain.valueobjectAutoMapping.AutoMappedVoEntity;
import tests.shared.persistence.domain.valueobjectAutoMapping.AutoMappedVoEntityId;
import tests.shared.persistence.domain.valueobjectAutoMapping.AutoMappedVoIdentityRef;
import tests.shared.persistence.domain.valueobjectAutoMapping.AutoMappedVoOneToManyEntity;
import tests.shared.persistence.domain.valueobjectAutoMapping.AutoMappedVoOneToManyEntity2;
import tests.shared.persistence.domain.valueobjectTwoLevel.VoAggregateTwoLevel;
import tests.shared.persistence.domain.valueobjectTwoLevel.VoAggregateTwoLevelId;
import tests.shared.persistence.domain.valueobjectTwoLevel.VoLevelOne;
import tests.shared.persistence.domain.valueobjectTwoLevel.VoLevelTwoA;
import tests.shared.persistence.domain.valueobjectTwoLevel.VoLevelTwoB;
import tests.shared.persistence.domain.valueobjects.ComplexVo;
import tests.shared.persistence.domain.valueobjects.SimpleVo;
import tests.shared.persistence.domain.valueobjects.SimpleVoOneToMany;
import tests.shared.persistence.domain.valueobjects.SimpleVoOneToMany2;
import tests.shared.persistence.domain.valueobjects.SimpleVoOneToMany3;
import tests.shared.persistence.domain.valueobjects.VoAggregateRoot;
import tests.shared.persistence.domain.valueobjects.VoAggregateRootId;
import tests.shared.persistence.domain.valueobjects.VoEntity;
import tests.shared.persistence.domain.valueobjects.VoEntityId;
import tests.shared.persistence.domain.valueobjects.VoIdentityRef;
import tests.shared.persistence.domain.valueobjects.VoOneToManyEntity;
import tests.shared.persistence.domain.valueobjects.VoOneToManyEntity2;
import tests.shared.persistence.domain.valueobjectsNested.MyEnum;
import tests.shared.persistence.domain.valueobjectsNested.NestedEnumSingleValued;
import tests.shared.persistence.domain.valueobjectsNested.NestedId;
import tests.shared.persistence.domain.valueobjectsNested.NestedSimpleVo;
import tests.shared.persistence.domain.valueobjectsNested.VoAggregateNested;
import tests.shared.persistence.domain.valueobjectsNested.VoAggregateNestedId;
import tests.shared.persistence.domain.valueobjectsPrimitive.ComplexVoPrimitive;
import tests.shared.persistence.domain.valueobjectsPrimitive.NestedVoPrimitive;
import tests.shared.persistence.domain.valueobjectsPrimitive.SimpleVoPrimitive;
import tests.shared.persistence.domain.valueobjectsPrimitive.VoAggregatePrimitive;
import tests.shared.persistence.domain.valueobjectsPrimitive.VoAggregatePrimitiveId;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.MonthDay;
import java.time.OffsetDateTime;
import java.time.Year;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class TestDataGenerator {

    public static OrderBv3 buildOrderBv3() {

        return OrderBv3.builder()
            .id(new OrderIdBv3(1L))
            .customerNumber(new CustomerNumberBv3("777777"))
            .priority(Byte.valueOf("1"))
            .deliveryAddress(
                DeliveryAddressBv3.builder()
                    .id(new DeliveryAddressIdBv3(1L))
                    .name("Thor")
                    .city("Donnerberg")
                    .postalCode("77777")
                    .street("Hammerallee 7")
                    .build()
            )
            .orderComments(newArrayListOf(
                OrderCommentBv3.builder()
                    .id(new OrderCommentIdBv3(1L))
                    .commentedAt(LocalDateTime.of(2021, 1, 1, 12, 0))
                    .commentText("Mach schnell sonst kommt der Hammer!")
                    .build(),
                OrderCommentBv3.builder()
                    .id(new OrderCommentIdBv3(2L))
                    .commentedAt(LocalDateTime.of(2021, 1, 2, 12, 0))
                    .commentText("Der Donnergott grüßt!")
                    .build()
            ))
            .orderStatus(
                OrderStatusBv3.builder()
                    .statusChangedAt(LocalDateTime.of(2021, 1, 1, 12, 1))
                    .statusCode(OrderStatusCodeEnumBv3.INITIAL)
                    .id(new OrderStatusIdBv3(1L))
                    .build()
            ).orderItems(
                newArrayListOf(
                    OrderItemBv3.builder()
                        .id(new OrderItemIdBv3(1L))
                        .articleId(new ArticleIdBv3(1L))
                        .quantity(100)
                        .unitPrice(PriceBv3.builder()
                            .amount(BigDecimal.ONE)
                            .currency(CurrencyEnumBv3.EUR)
                            .build())
                        .build(),
                    OrderItemBv3.builder()
                        .id(new OrderItemIdBv3(2L))
                        .articleId(new ArticleIdBv3(2L))
                        .quantity(10)
                        .unitPrice(PriceBv3.builder()
                            .amount(BigDecimal.TEN)
                            .currency(CurrencyEnumBv3.EUR)
                            .build())
                        .build()
                )
            )
            .build();
    }

    public static List<OrderBv3> buildManyOrdersBv3() {
        List<OrderBv3> orders = new ArrayList<>();
        for (long i = 1; i < 11; i++) {
            OrderBv3 b = OrderBv3.builder()
                .id(new OrderIdBv3(i))
                .customerNumber(new CustomerNumberBv3("" + 777777 + i))
                .priority(Byte.valueOf("1"))
                .deliveryAddress(
                    DeliveryAddressBv3.builder()
                        .id(new DeliveryAddressIdBv3(i))
                        .name("Thor" + i)
                        .city("Donnerberg")
                        .postalCode("77777")
                        .street("Hammerallee 7")
                        .build()
                )
                .orderComments(newArrayListOf(
                    OrderCommentBv3.builder()
                        .id(new OrderCommentIdBv3(i))
                        .commentedAt(LocalDateTime.of(2021, 1, 1, 12, 0))
                        .commentText("Mach schnell sonst kommt der Hammer!")
                        .build(),
                    OrderCommentBv3.builder()
                        .id(new OrderCommentIdBv3(i + 10))
                        .commentedAt(LocalDateTime.of(2021, 1, 2, 12, 0))
                        .commentText("Der Donnergott grüßt!")
                        .build()
                ))
                .orderStatus(
                    OrderStatusBv3.builder()
                        .statusChangedAt(LocalDateTime.of(2021, 1, 1, 12, 1))
                        .statusCode(OrderStatusCodeEnumBv3.INITIAL)
                        .id(new OrderStatusIdBv3(i))
                        .build()
                ).orderItems(
                    newArrayListOf(
                        OrderItemBv3.builder()
                            .id(new OrderItemIdBv3(i))
                            .articleId(new ArticleIdBv3(1L))
                            .quantity(100)
                            .unitPrice(PriceBv3.builder()
                                .amount(BigDecimal.ONE)
                                .currency(CurrencyEnumBv3.EUR)
                                .build())
                            .build(),
                        OrderItemBv3.builder()
                            .id(new OrderItemIdBv3(i + 10))
                            .articleId(new ArticleIdBv3(2L))
                            .quantity(10)
                            .unitPrice(PriceBv3.builder()
                                .amount(BigDecimal.TEN)
                                .currency(CurrencyEnumBv3.EUR)
                                .build())
                            .build()
                    )
                )
                .promoCodes(newArrayListOf(
                    PromoCodeBv3.builder().value("Code1").build(),
                    PromoCodeBv3.builder().value("Code2").build()
                ))
                .build();
            orders.add(b);
        }
        return orders;
    }

    public static TestRoot buildTestRootComplex() {
        TestEntity5 testEntity5_1 = TestEntity5.builder()
            .id(new TestEntity5Id(11L))
            .testEntity4Id(new TestEntity4Id(9L))
            .testEntity6(TestEntity6.builder()
                .id(new TestEntity6Id(1L))
                .name("Test6_1")
                .build())
            .testRootId(new TestRootId(1L))
            .name("Test5_1")
            .build();

        TestEntity5 testEntity5_2 = TestEntity5.builder()
            .id(new TestEntity5Id(12L))
            .testEntity4Id(new TestEntity4Id(9L))
            .testEntity6(TestEntity6.builder()
                .id(new TestEntity6Id(2L))
                .name("Test6_2")
                .build())
            .testRootId(new TestRootId(1L))
            .name("Test5_2")
            .build();

        TestEntity5 testEntity5_3 = TestEntity5.builder()
            .id(new TestEntity5Id(13L))
            .testEntity4Id(new TestEntity4Id(9L))
            .testEntity6(TestEntity6.builder()
                .id(new TestEntity6Id(3L))
                .name("Test6_3")
                .build())
            .testRootId(new TestRootId(1L))
            .name("Test5_3")
            .build();

        TestEntity4 testEntity4 = TestEntity4.builder()
            .id(new TestEntity4Id(9L))
            .name("TestEntity 4 1")
            .testEntity5List(Arrays.asList(testEntity5_1, testEntity5_2, testEntity5_3))
            .testEntity3Id(new TestEntity3Id(6L))
            .build();

        TestEntity4 testEntity4_2 = TestEntity4.builder()
            .id(new TestEntity4Id(10L))
            .name("TestEntity 4 1")
            .testEntity3Id(new TestEntity3Id(6L))
            .build();


        TestEntity3 t2A_3_1 = TestEntity3.builder()
            .id(new TestEntity3Id(5L))
            .name("Test2ATest3_1")
            .testRootId(new TestRootId(1L))
            .testEntity2Id(new TestEntity2Id(3L))
            .build();

        TestEntity3 t2A_3_2 = TestEntity3.builder()
            .id(new TestEntity3Id(6L))
            .name("Test2ATest3_2")
            .testEntity4List(newArrayListOf(testEntity4, testEntity4_2))
            .testRootId(new TestRootId(1L))
            .testEntity2Id(new TestEntity2Id(3L))
            .build();

        TestEntity3 t2B_3_1 = TestEntity3.builder()
            .id(new TestEntity3Id(7L))
            .name("Test2BTest3_1")
            .testRootId(new TestRootId(1L))
            .testEntity2Id(new TestEntity2Id(4L))
            .build();

        TestEntity3 t2B_3_2 = TestEntity3.builder()
            .id(new TestEntity3Id(8L))
            .name("Test2BTest3_2")
            .testRootId(new TestRootId(1L))
            .testEntity2Id(new TestEntity2Id(4L))
            .build();

        return TestRoot.builder()
            .id(new TestRootId(1L))
            .name("TestRoot")
            .testEntity1(TestEntity1.builder()
                .id(new TestEntity1Id(2L))
                .name("TestEntity1")
                .testRootId(new TestRootId(1L))
                .testEntity2A(TestEntity2.builder()
                    .id(new TestEntity2Id(3L))
                    .name("TestEntity 2 A")
                    .testRootId(new TestRootId(1L))
                    .testEntity3List(newArrayListOf(t2A_3_1, t2A_3_2))
                    .build())
                .testEntity2B(TestEntity2.builder()
                    .id(new TestEntity2Id(4L))
                    .name("TestEntity 2 B")
                    .testRootId(new TestRootId(1L))
                    .testEntity3List(newArrayListOf(t2B_3_1, t2B_3_2))
                    .build())
                .build())
            .build();
    }

    public static TestRootHierarchical buildTestRootHierarchicalOnlyRoot() {
        return TestRootHierarchical.builder()
            .id(new TestRootHierarchicalId(1L))
            .name("TestRoot")
            .build();
    }

    public static TestRootHierarchical buildTestRootHierarchicalCompleteLevel1() {
        return TestRootHierarchical.builder()
            .id(new TestRootHierarchicalId(1L))
            .name("TestRoot")
            .child(TestRootHierarchical.builder()
                .id(new TestRootHierarchicalId(2L))
                .parentId(new TestRootHierarchicalId(1L))
                .name("TestChild1")
                .build())
            .build();
    }

    public static TestRootHierarchical buildTestRootHierarchicalCompleteLevel2() {
        return TestRootHierarchical.builder()
            .id(new TestRootHierarchicalId(1L))
            .name("TestRoot")
            .child(TestRootHierarchical.builder()
                .id(new TestRootHierarchicalId(2L))
                .parentId(new TestRootHierarchicalId(1L))
                .name("TestChild1")
                .child(TestRootHierarchical.builder()
                    .id(new TestRootHierarchicalId(3L))
                    .parentId(new TestRootHierarchicalId(2L))
                    .name("TestChild2")
                    .build())
                .build())
            .build();
    }

    public static TestRootHierarchical buildTestRootHierarchicalCompleteLevel3() {
        return TestRootHierarchical.builder()
            .id(new TestRootHierarchicalId(1L))
            .name("TestRoot")
            .child(TestRootHierarchical.builder()
                .id(new TestRootHierarchicalId(2L))
                .parentId(new TestRootHierarchicalId(1L))
                .name("TestChild1")
                .child(TestRootHierarchical.builder()
                    .id(new TestRootHierarchicalId(3L))
                    .parentId(new TestRootHierarchicalId(2L))
                    .name("TestChild2")
                    .child(TestRootHierarchical.builder()
                        .id(new TestRootHierarchicalId(4L))
                        .parentId(new TestRootHierarchicalId(3L))
                        .name("TestChild3")
                        .build())
                    .build())
                .build())
            .build();
    }

    public static TestRootHierarchicalBackref buildTestRootHierarchicalBackrefOnlyRoot() {
        return TestRootHierarchicalBackref.builder()
            .id(new TestRootHierarchicalBackrefId(1L))
            .name("TestRoot")
            .build();
    }

    public static TestRootHierarchicalBackref buildTestRootHierarchicalBackrefCompleteLevel1() {
        TestRootHierarchicalBackref tr = buildTestRootHierarchicalBackrefOnlyRoot();
        TestRootHierarchicalBackref child = TestRootHierarchicalBackref.builder()
            .id(new TestRootHierarchicalBackrefId(2L))
            .parent(tr)
            .name("TestChild1")
            .build();
        tr.setChild(child);
        return tr;
    }

    public static TestRootHierarchicalBackref buildTestRootHierarchicalBackrefCompleteLevel2() {
        TestRootHierarchicalBackref tr = buildTestRootHierarchicalBackrefCompleteLevel1();

        TestRootHierarchicalBackref child2 = TestRootHierarchicalBackref.builder()
            .id(new TestRootHierarchicalBackrefId(3L))
            .parent(tr.getChild())
            .name("TestChild2")
            .build();
        tr.getChild().setChild(child2);
        return tr;
    }

    public static TestRootHierarchicalBackref buildTestRootHierarchicalBackrefCompleteLevel3() {
        TestRootHierarchicalBackref tr = buildTestRootHierarchicalBackrefCompleteLevel2();

        TestRootHierarchicalBackref child3 = TestRootHierarchicalBackref.builder()
            .id(new TestRootHierarchicalBackrefId(4L))
            .parent(tr.getChild().getChild())
            .name("TestChild3")
            .build();
        tr.getChild().getChild().setChild(child3);
        return tr;
    }

    public static TestRootManyToMany buildManyToManyOnlyRoot() {
        return TestRootManyToMany.builder()
            .id(new TestRootManyToManyId(1L))
            .name("TestRoot")
            .testEntityManyToManyAList(new ArrayList<>())
            .build();
    }

    public static TestRootManyToMany buildManyToManyComplete() {
        TestRootManyToMany tr = TestRootManyToMany.builder()
            .id(new TestRootManyToManyId(1L))
            .name("TestRoot")
            .testEntityManyToManyAList(new ArrayList<>())
            .build();

        TestEntityManyToManyA a1 = TestEntityManyToManyA.builder()
            .id(new TestEntityManyToManyAId(2L))
            .name("TestEntityA1")
            .testRootManyToMany(tr)
            .testEntityManyToManyJoinList(newArrayListOf(

                TestEntityManyToManyJoin.builder()
                    .id(new TestEntityManyToManyJoinId(5L))
                    .testEntityManyToManyAId(new TestEntityManyToManyAId(2L))
                    .testEntityManyToManyB(TestEntityManyToManyB.builder()
                        .id(new TestEntityManyToManyBId(6L))
                        .name("TestEntityB1")
                        .build()
                    )
                    .build(),

                TestEntityManyToManyJoin.builder()
                    .id(new TestEntityManyToManyJoinId(7L))
                    .testEntityManyToManyAId(new TestEntityManyToManyAId(2L))
                    .testEntityManyToManyB(TestEntityManyToManyB.builder()
                        .id(new TestEntityManyToManyBId(8L))
                        .name("TestEntityB2")
                        .build()
                    )
                    .build()
            ))
            .build();

        TestEntityManyToManyA a2 = TestEntityManyToManyA.builder()
            .id(new TestEntityManyToManyAId(3L))
            .name("TestEntityA2")
            .testRootManyToMany(tr)
            .testEntityManyToManyJoinList(newArrayListOf(
                TestEntityManyToManyJoin.builder()
                    .id(new TestEntityManyToManyJoinId(9L))
                    .testEntityManyToManyAId(new TestEntityManyToManyAId(3L))
                    .testEntityManyToManyB(TestEntityManyToManyB.builder()
                        .id(new TestEntityManyToManyBId(10L))
                        .name("TestEntityB3")
                        .build()
                    )
                    .build(),

                TestEntityManyToManyJoin.builder()
                    .id(new TestEntityManyToManyJoinId(11L))
                    .testEntityManyToManyAId(new TestEntityManyToManyAId(3L))
                    .testEntityManyToManyB(TestEntityManyToManyB.builder()
                        .id(new TestEntityManyToManyBId(8L))
                        .name("TestEntityB2")
                        .build()
                    )
                    .build()
            )).build();
        tr.getTestEntityManyToManyAList().add(a1);
        tr.getTestEntityManyToManyAList().add(a2);
        return tr;
    }

    public static VoAggregateThreeLevel buildVoAggregateThreeLevelMax() {
        return VoAggregateThreeLevel.builder()
            .identificationNumber(new VoAggregateThreeLevelId(3L))
            .info("TestMax")
            .myComplexVo(ComplexVo.builder()
                .valueA("myComplex_ValueA")
                .valueB(SimpleVo.builder().value("myComplex_ValueB").build())
                .build())
            .threeLevelVo(
                ThreeLevelVo.builder()
                    .levelTwoA(
                        ThreeLevelVoLevelTwo.builder()
                            .levelThreeA(ThreeLevelVoLevelThree.builder()
                                .text("2_A_3_A_test")
                                .another("2_A_3_A_another")
                                .build())
                            .levelThreeB(ThreeLevelVoLevelThree.builder()
                                .text("2_A_3_B_test")
                                .another("2_A_3_B_another")
                                .build())
                            .build()
                    )
                    .levelTwoB(
                        ThreeLevelVoLevelTwo.builder()
                            .levelThreeA(ThreeLevelVoLevelThree.builder()
                                .text("2_B_3_A_test")
                                .another("2_B_3_A_another")
                                .build())
                            .levelThreeB(ThreeLevelVoLevelThree.builder()
                                .text("2_B_3_B_test")
                                .another("2_B_3_B_another")
                                .build())
                            .build()
                    )
                    .ownValue(5)
                    .build()

            )
            .build();
    }

    public static VoAggregateThreeLevel buildVoAggregateThreeLevelMiddle() {
        return VoAggregateThreeLevel.builder()
            .identificationNumber(new VoAggregateThreeLevelId(2L))
            .info("TestMiddle")
            .threeLevelVo(
                ThreeLevelVo.builder()
                    .levelTwoA(
                        ThreeLevelVoLevelTwo.builder()
                            .levelThreeA(ThreeLevelVoLevelThree.builder()
                                .text("2_A_3_A_test")
                                .another("2_A_3_A_another")
                                .build())
                            .build()
                    )
                    .ownValue(5)
                    .build()
            )
            .build();
    }

    public static VoAggregateThreeLevel buildVoAggregateThreeLevelMin() {
        return VoAggregateThreeLevel.builder()
            .identificationNumber(new VoAggregateThreeLevelId(1L))
            .build();
    }

    public static TestRootOneToMany buildOneToManyOnlyRoot() {
        return TestRootOneToMany.builder()
            .id(new TestRootOneToManyId(1L))
            .name("TestRoot")
            .testEntityOneToManyList(new ArrayList<>())
            .build();
    }

    public static TestRootOneToMany buildOneToManyComplete() {
        return TestRootOneToMany.builder()
            .id(new TestRootOneToManyId(1L))
            .name("TestRoot")
            .testEntityOneToManyList(newArrayListOf(
                TestEntityOneToMany.builder()
                    .id(new TestEntityOneToManyId(2L))
                    .name("TestEntity")
                    .testRootId(new TestRootOneToManyId(1L))
                    .build(),
                TestEntityOneToMany.builder()
                    .id(new TestEntityOneToManyId(3L))
                    .name("TestEntity")
                    .testRootId(new TestRootOneToManyId(1L))
                    .build())
            )
            .build();
    }

    public static TestRootOneToOneFollowing buildOneToOneFollowingOnlyRoot() {
        return TestRootOneToOneFollowing.builder()
            .id(new TestRootOneToOneFollowingId(1L))
            .name("TestRoot")
            .build();
    }

    public static TestRootOneToOneFollowing buildOneToOneFollowingComplete() {
        return TestRootOneToOneFollowing.builder()
            .id(new TestRootOneToOneFollowingId(1L))
            .name("TestRoot")
            .testEntityOneToOneFollowing(TestEntityOneToOneFollowing.builder()
                .id(new TestEntityOneToOneFollowingId(2L))
                .name("TestEntity")
                .testRootId(new TestRootOneToOneFollowingId(1L))
                .build())
            .build();
    }

    public static TestRootOneToOneFollowingLeading buildOneToOneFollowingLeadingOnlyRoot() {
        return TestRootOneToOneFollowingLeading.builder()
            .id(new TestRootOneToOneFollowingLeadingId(1L))
            .name("TestRoot")
            .build();
    }

    public static TestRootOneToOneFollowingLeading buildOneToOneFollowingLeadingComplete() {
        return TestRootOneToOneFollowingLeading.builder()
            .id(new TestRootOneToOneFollowingLeadingId(1L))
            .name("TestRoot")
            .testEntityAOneToOneFollowingLeading(TestEntityAOneToOneFollowingLeading.builder()
                .id(new TestEntityAOneToOneFollowingLeadingId(2L))
                .name("TestEntityA")
                .testRootId(new TestRootOneToOneFollowingLeadingId(1L))
                .build())
            .testEntityBOneToOneFollowingLeading(TestEntityBOneToOneFollowingLeading.builder()
                .id(new TestEntityBOneToOneFollowingLeadingId(3L))
                .name("TestEntityB")
                .build())
            .build();
    }

    public static TestRootOneToOneLeading buildOneToOneLeadingOnlyRoot() {
        return TestRootOneToOneLeading.builder()
            .id(new TestRootOneToOneLeadingId(1L))
            .name("TestRoot")
            .build();
    }

    public static TestRootOneToOneLeading buildOneToOneLeadingComplete() {
        return TestRootOneToOneLeading.builder()
            .id(new TestRootOneToOneLeadingId(1L))
            .name("TestRoot")
            .testEntityOneToOneLeading(TestEntityOneToOneLeading.builder()
                .id(new TestEntityOneToOneLeadingId(2L))
                .name("TestEntity")
                .build())
            .build();
    }

    public static TestRootSimple buildTestRootSimple() {
        return TestRootSimple.builder()
            .id(new TestRootSimpleId(1L))
            .name("TestRoot")
            .build();
    }

    public static TestRootSimpleIgnoring buildTestRootSimpleIgnoring() {
        return TestRootSimpleIgnoring.builder()
            .id(new TestRootSimpleIgnoringId(1L))
            .name("TestRoot")
            .build();
    }

    public static TestRootSimpleUuid buildTestRootSimpleUUID() {
        UUID uuid = UUID.randomUUID();
        return TestRootSimpleUuid.builder()
            .id(new TestRootSimpleUuidId(uuid))
            .name("TestRoot")
            .build();
    }

    public static VoAggregateRoot buildVoAggregateMaxWithEntity() {
        return VoAggregateRoot.builder()
            .id(new VoAggregateRootId(4L))
            .text("Test")
            .myComplexVo(ComplexVo.builder()
                .valueA("ValueA")
                .valueB(new SimpleVo("ValueB"))
                .build())
            .mySimpleVo(SimpleVo.builder()
                .value("ValueSimpleOneToOe")
                .build())
            .valueObjectsOneToMany(newArrayListOf(
                SimpleVoOneToMany.builder()
                    .value("OneToMany1")
                    .build(),
                SimpleVoOneToMany.builder()
                    .value("OneToMany2")
                    .build(),
                SimpleVoOneToMany.builder()
                    .value("OneToMany3")
                    .build()
            ))
            .valueObjectsOneToMany2(newArrayListOf(
                SimpleVoOneToMany2.builder()
                    .value("OneToMany2_1")
                    .oneToMany3Set(new HashSet<>(newArrayListOf(
                        SimpleVoOneToMany3.builder()
                            .value("OneToMany3_2_1")
                            .build()
                        ,
                        SimpleVoOneToMany3.builder()
                            .value("OneToMany3_2_2")
                            .build()
                    )
                    ))
                    .build(),
                SimpleVoOneToMany2.builder()
                    .value("OneToMany2_2")
                    .build(),
                SimpleVoOneToMany2.builder()
                    .value("OneToMany2_3")
                    .oneToMany3Set(new HashSet<>(newArrayListOf(
                        SimpleVoOneToMany3.builder()
                            .value("OneToMany3_3_1")
                            .build()
                    )
                    ))
                    .build()
            ))
            .entities(
                newArrayListOf(
                    VoEntity.builder()
                        .id(new VoEntityId(1L))
                        .rootId(new VoAggregateRootId(4L))
                        .text("Entity1")
                        .valueObjectsOneToMany(
                            new HashSet<>(newArrayListOf(
                                VoOneToManyEntity.builder().value("vo1")
                                    .oneToManySet(
                                        new HashSet<>(newArrayListOf(
                                            VoOneToManyEntity2.builder().value("innerVo1").build(),
                                            VoOneToManyEntity2.builder().value("innerVo2").build()
                                        ))).build(),
                                VoOneToManyEntity.builder().value("vo2")
                                    .oneToManySet(
                                        new HashSet<>(newArrayListOf(
                                            VoOneToManyEntity2.builder().value("innerVo3").build(),
                                            VoOneToManyEntity2.builder().value("innerVo4").build()
                                        ))).build(),
                                VoOneToManyEntity.builder().value("vo3").build()
                            )))
                        .build(),
                    VoEntity.builder()
                        .rootId(new VoAggregateRootId(4L))
                        .id(new VoEntityId(2L))
                        .text("Entity2")
                        .valueObjectsOneToMany(
                            new HashSet<>(newArrayListOf(
                                VoOneToManyEntity.builder().value("vo1")
                                    .oneToManySet(
                                        new HashSet<>(newArrayListOf(
                                            VoOneToManyEntity2.builder().value("innerVo1").build(),
                                            VoOneToManyEntity2.builder().value("innerVo2").build()
                                        ))).build()
                            )))
                        .build(),
                    VoEntity.builder()
                        .id(new VoEntityId(3L))
                        .rootId(new VoAggregateRootId(4L))
                        .text("Entity3")
                        .build()
                )
            )
            .build();
    }

    public static AutoMappedVoAggregateRoot buildAutoMappedVoAggregateMaxWithEntity() {
        return AutoMappedVoAggregateRoot.builder()
            .id(new AutoMappedVoAggregateRootId(4L))
            .text("Test")
            .myComplexVo(AutoMappedComplexVo.builder()
                .valueA("ValueA")
                .valueB(new AutoMappedSimpleVo("ValueB"))
                .build())
            .mySimpleVo(AutoMappedSimpleVo.builder()
                .value("ValueSimpleOneToOe")
                .build())
            .valueObjectsOneToMany(newArrayListOf(
                AutoMappedSimpleVoOneToMany.builder()
                    .value("OneToMany1")
                    .build(),
                AutoMappedSimpleVoOneToMany.builder()
                    .value("OneToMany2")
                    .build(),
                AutoMappedSimpleVoOneToMany.builder()
                    .value("OneToMany3")
                    .build()
            ))
            .valueObjectsOneToMany2(newArrayListOf(
                AutoMappedSimpleVoOneToMany2.builder()
                    .value("OneToMany2_1")
                    .oneToMany3Set(new HashSet<>(newArrayListOf(
                        AutoMappedSimpleVoOneToMany3.builder()
                            .value("OneToMany3_2_1")
                            .build()
                        ,
                        AutoMappedSimpleVoOneToMany3.builder()
                            .value("OneToMany3_2_2")
                            .build()
                    )
                    ))
                    .build(),
                AutoMappedSimpleVoOneToMany2.builder()
                    .value("OneToMany2_2")
                    .build(),
                AutoMappedSimpleVoOneToMany2.builder()
                    .value("OneToMany2_3")
                    .oneToMany3Set(new HashSet<>(newArrayListOf(
                        AutoMappedSimpleVoOneToMany3.builder()
                            .value("OneToMany3_3_1")
                            .build()
                    )
                    ))
                    .build()
            ))
            .entities(
                newArrayListOf(
                    AutoMappedVoEntity.builder()
                        .id(new AutoMappedVoEntityId(1L))
                        .rootId(new AutoMappedVoAggregateRootId(4L))
                        .text("Entity1")
                        .valueObjectsOneToMany(
                            new HashSet<>(newArrayListOf(
                                AutoMappedVoOneToManyEntity.builder().value("vo1")
                                    .oneToManySet(
                                        new HashSet<>(newArrayListOf(
                                            AutoMappedVoOneToManyEntity2.builder().value("innerVo1").build(),
                                            AutoMappedVoOneToManyEntity2.builder().value("innerVo2").build()
                                        ))).build(),
                                AutoMappedVoOneToManyEntity.builder().value("vo2")
                                    .oneToManySet(
                                        new HashSet<>(newArrayListOf(
                                            AutoMappedVoOneToManyEntity2.builder().value("innerVo3").build(),
                                            AutoMappedVoOneToManyEntity2.builder().value("innerVo4").build()
                                        ))).build(),
                                AutoMappedVoOneToManyEntity.builder().value("vo3").build()
                            )))
                        .build(),
                    AutoMappedVoEntity.builder()
                        .rootId(new AutoMappedVoAggregateRootId(4L))
                        .id(new AutoMappedVoEntityId(2L))
                        .text("Entity2")
                        .valueObjectsOneToMany(
                            new HashSet<>(newArrayListOf(
                                AutoMappedVoOneToManyEntity.builder().value("vo1")
                                    .oneToManySet(
                                        new HashSet<>(newArrayListOf(
                                            AutoMappedVoOneToManyEntity2.builder().value("innerVo1").build(),
                                            AutoMappedVoOneToManyEntity2.builder().value("innerVo2").build()
                                        ))).build()
                            )))
                        .build(),
                    AutoMappedVoEntity.builder()
                        .id(new AutoMappedVoEntityId(3L))
                        .rootId(new AutoMappedVoAggregateRootId(4L))
                        .text("Entity3")
                        .build()
                )
            )
            .build();
    }

    public static VoAggregateRoot buildVoAggregateMax() {
        return VoAggregateRoot.builder()
            .id(new VoAggregateRootId(3L))
            .text("Test")
            .myComplexVo(ComplexVo.builder()
                .valueA("ValueA")
                .valueB(new SimpleVo("ValueB"))
                .build())
            .mySimpleVo(SimpleVo.builder()
                .value("ValueSimpleOneToOe")
                .build())
            .valueObjectsOneToMany(newArrayListOf(
                SimpleVoOneToMany.builder()
                    .value("OneToMany1")
                    .build(),
                SimpleVoOneToMany.builder()
                    .value("OneToMany2")
                    .build(),
                SimpleVoOneToMany.builder()
                    .value("OneToMany3")
                    .build()
            ))
            .valueObjectsOneToMany2(newArrayListOf(
                SimpleVoOneToMany2.builder()
                    .value("OneToMany2_1")
                    .oneToMany3Set(new HashSet<>(newArrayListOf(
                        SimpleVoOneToMany3.builder()
                            .value("OneToMany3_2_1")
                            .build()
                        ,
                        SimpleVoOneToMany3.builder()
                            .value("OneToMany3_2_2")
                            .build()
                    )
                    ))
                    .build(),
                SimpleVoOneToMany2.builder()
                    .value("OneToMany2_2")
                    .build(),
                SimpleVoOneToMany2.builder()
                    .value("OneToMany2_3")
                    .oneToMany3Set(new HashSet<>(newArrayListOf(
                        SimpleVoOneToMany3.builder()
                            .value("OneToMany3_3_1")
                            .build()
                    )
                    ))
                    .build()
            ))
            .voIdentityRef(VoIdentityRef.builder()
                .value("ID_REF_VALUE")
                .idRef(new VoEntityId(18L))
                .build())
            .build();
    }

    public static AutoMappedVoAggregateRoot buildAutoMappedVoAggregateMax() {
        return AutoMappedVoAggregateRoot.builder()
            .id(new AutoMappedVoAggregateRootId(3L))
            .text("Test")
            .myComplexVo(AutoMappedComplexVo.builder()
                .valueA("ValueA")
                .valueB(new AutoMappedSimpleVo("ValueB"))
                .build())
            .mySimpleVo(AutoMappedSimpleVo.builder()
                .value("ValueSimpleOneToOe")
                .build())
            .valueObjectsOneToMany(newArrayListOf(
                AutoMappedSimpleVoOneToMany.builder()
                    .value("OneToMany1")
                    .build(),
                AutoMappedSimpleVoOneToMany.builder()
                    .value("OneToMany2")
                    .build(),
                AutoMappedSimpleVoOneToMany.builder()
                    .value("OneToMany3")
                    .build()
            ))
            .valueObjectsOneToMany2(newArrayListOf(
                AutoMappedSimpleVoOneToMany2.builder()
                    .value("OneToMany2_1")
                    .oneToMany3Set(new HashSet<>(newArrayListOf(
                        AutoMappedSimpleVoOneToMany3.builder()
                            .value("OneToMany3_2_1")
                            .build()
                        ,
                        AutoMappedSimpleVoOneToMany3.builder()
                            .value("OneToMany3_2_2")
                            .build()
                    )
                    ))
                    .build(),
                AutoMappedSimpleVoOneToMany2.builder()
                    .value("OneToMany2_2")
                    .build(),
                AutoMappedSimpleVoOneToMany2.builder()
                    .value("OneToMany2_3")
                    .oneToMany3Set(new HashSet<>(newArrayListOf(
                        AutoMappedSimpleVoOneToMany3.builder()
                            .value("OneToMany3_3_1")
                            .build()
                    )
                    ))
                    .build()
            ))
            .voIdentityRef(AutoMappedVoIdentityRef.builder()
                .value("ID_REF_VALUE")
                .idRef(new AutoMappedVoEntityId(18L))
                .build())
            .build();
    }

    public static VoAggregateRoot buildVoAggregateMiddle() {
        return VoAggregateRoot.builder()
            .id(new VoAggregateRootId(1L))
            .text("Test")
            .myComplexVo(ComplexVo.builder()
                .valueA("ValueA")
                .valueB(new SimpleVo("ValueB"))
                .build())
            .mySimpleVo(SimpleVo.builder()
                .value("ValueSimpleOneToOe")
                .build())
            .valueObjectsOneToMany(newArrayListOf(
                SimpleVoOneToMany.builder()
                    .value("OneToMany1")
                    .build(),
                SimpleVoOneToMany.builder()
                    .value("OneToMany2")
                    .build(),
                SimpleVoOneToMany.builder()
                    .value("OneToMany3")
                    .build()
            ))
            .voIdentityRef(VoIdentityRef.builder()
                .value("ID_REF_VALUE")
                .idRef(new VoEntityId(18L))
                .build())
            .build();
    }

    public static AutoMappedVoAggregateRoot buildAutoMappedVoAggregateMiddle() {
        return AutoMappedVoAggregateRoot.builder()
            .id(new AutoMappedVoAggregateRootId(1L))
            .text("Test")
            .myComplexVo(AutoMappedComplexVo.builder()
                .valueA("ValueA")
                .valueB(new AutoMappedSimpleVo("ValueB"))
                .build())
            .mySimpleVo(AutoMappedSimpleVo.builder()
                .value("ValueSimpleOneToOe")
                .build())
            .valueObjectsOneToMany(newArrayListOf(
                AutoMappedSimpleVoOneToMany.builder()
                    .value("OneToMany1")
                    .build(),
                AutoMappedSimpleVoOneToMany.builder()
                    .value("OneToMany2")
                    .build(),
                AutoMappedSimpleVoOneToMany.builder()
                    .value("OneToMany3")
                    .build()
            ))
            .voIdentityRef(AutoMappedVoIdentityRef.builder()
                .value("ID_REF_VALUE")
                .idRef(new AutoMappedVoEntityId(18L))
                .build())
            .build();
    }

    public static VoAggregateRoot buildVoAggregateMin() {
        return VoAggregateRoot.builder()
            .id(new VoAggregateRootId(2L))
            .mySimpleVo(SimpleVo.builder()
                .value("ValueSimpleOneToOe2")
                .build()
            )
            .build();
    }

    public static VoAggregateRoot buildVoAggregateDuplicates() {
        return VoAggregateRoot.builder()
            .id(new VoAggregateRootId(3L))
            .mySimpleVo(SimpleVo.builder()
                .value("ValueSimpleOneToOe2")
                .build()
            )
            .valueObjectsOneToMany(
                newArrayListOf(
                    SimpleVoOneToMany.builder()
                        .value("NEU")
                        .build(),
                    SimpleVoOneToMany.builder()
                        .value("NEU")
                        .build()
                )
            )
            .build();
    }

    public static VoAggregateRoot buildVoAggregateDuplicatesMultipleCollections() {
        return VoAggregateRoot.builder()
            .id(new VoAggregateRootId(4L))
            .mySimpleVo(SimpleVo.builder()
                .value("ValueSimpleOneToOe2")
                .build()
            )
            .valueObjectsOneToMany(
                newArrayListOf(
                    SimpleVoOneToMany.builder()
                        .value("NEU")
                        .build(),
                    SimpleVoOneToMany.builder()
                        .value("NEU")
                        .build()
                )
            )
            .valueObjectsOneToMany2(
                newArrayListOf(
                    SimpleVoOneToMany2.builder()
                        .oneToMany3Set(new HashSet<>(newArrayListOf(
                            SimpleVoOneToMany3.builder()
                                .value("Duplicate")
                                .build()
                            ))
                        )
                        .value("NEU")
                        .build(),
                    SimpleVoOneToMany2.builder()
                        .oneToMany3Set(new HashSet<>(newArrayListOf(
                                SimpleVoOneToMany3.builder()
                                    .value("Duplicate")
                                    .build()
                            ))
                        )
                        .value("NEU")
                        .build()
                )
            )
            .build();
    }

    public static AutoMappedVoAggregateRoot buildAutoMappedVoAggregateMin() {
        return AutoMappedVoAggregateRoot.builder()
            .id(new AutoMappedVoAggregateRootId(2L))
            .mySimpleVo(AutoMappedSimpleVo.builder()
                .value("ValueSimpleOneToOe2")
                .build()
            )
            .build();
    }

    public static List<TestRootOneToOneFollowing> buildManyOneToOneFollowingComplete() {
        TestRootOneToOneFollowing tr1 = TestRootOneToOneFollowing.builder()
            .id(new TestRootOneToOneFollowingId(1L))
            .name("TestRoot1")
            .testEntityOneToOneFollowing(TestEntityOneToOneFollowing.builder()
                .id(new TestEntityOneToOneFollowingId(2L))
                .name("TestEntity1")
                .testRootId(new TestRootOneToOneFollowingId(1L))
                .build())
            .build();
        TestRootOneToOneFollowing tr2 = TestRootOneToOneFollowing.builder()
            .id(new TestRootOneToOneFollowingId(3L))
            .name("TestRoot2")
            .testEntityOneToOneFollowing(TestEntityOneToOneFollowing.builder()
                .id(new TestEntityOneToOneFollowingId(4L))
                .name("TestEntity2")
                .testRootId(new TestRootOneToOneFollowingId(3L))
                .build())
            .build();
        return Arrays.asList(tr1, tr2);
    }


    public static OptionalAggregate buildOptionalAggregateMin() {
        return OptionalAggregate.builder()
            .id(new OptionalAggregateId(1L))
            .mandatoryText("MandatoryText")
            .mandatorySimpleValueObject(
                MySimpleValueObject
                    .builder()
                    .value("MandatorySimple")
                    .build())
            .mandatoryComplexValueObject(
                MyComplexValueObject
                    .builder()
                    .mandatoryText("ComplMandatoryText")
                    .mandatorySimpleValueObject(
                        MySimpleValueObject
                            .builder()
                            .value("ComSimMandatoryText")
                            .build())
                    .build())
            .refValueObject(RefValueObject
                .builder()
                .mandatoryText("TextMandat")
                .build())
            .build();
    }

    public static OptionalAggregate buildOptionalAggregateMax() {
        return OptionalAggregate.builder()
            .id(new OptionalAggregateId(1L))
            .mandatoryText("MandatoryText")
            .mandatorySimpleValueObject(
                MySimpleValueObject
                    .builder()
                    .value("MandatorySimple")
                    .build())
            .mandatoryComplexValueObject(
                MyComplexValueObject
                    .builder()
                    .mandatoryText("ComplMandatoryText")
                    .mandatorySimpleValueObject(
                        MySimpleValueObject
                            .builder()
                            .value("ComSimMandatoryText")
                            .build())
                    .build())
            .optionalText("OptionalText")
            .optionalLong(5L)
            .optionalSimpleValueObject(
                MySimpleValueObject
                    .builder()
                    .value("OptionalSimple")
                    .build()
            )
            .optionalComplexValueObject(
                MyComplexValueObject
                    .builder()
                    .mandatoryText("OComplMandatoryText")
                    .optionalText("OComOptionalText")
                    .optionalLong(6L)
                    .mandatorySimpleValueObject(
                        MySimpleValueObject
                            .builder()
                            .value("OComSimMandatoryText")
                            .build())
                    .optionalSimpleValueObject(MySimpleValueObject
                        .builder()
                        .value("OComSimOptionalText")
                        .build()
                    )
                    .build()
            )
            .optionalEntity(
                OptionalEntity
                    .builder()
                    .id(new OptionalEntityId(2L))
                    .optionalText("E2OptionalText")
                    .mandatoryText("E2MandatoryText")
                    .mandatorySimpleValueObject(
                        MySimpleValueObject
                            .builder()
                            .value("E2SimMandatoryText")
                            .build())
                    .optionalSimpleValueObject(MySimpleValueObject
                        .builder()
                        .value("E2SimOptionalText")
                        .build())
                    .mandatoryComplexValueObject(
                        MyComplexValueObject
                            .builder()
                            .mandatoryText("E2ComplMandatoryText")
                            .optionalText("E2ComplMandatOT")
                            .mandatorySimpleValueObject(
                                MySimpleValueObject
                                    .builder()
                                    .value("E2ComSimMandatText")
                                    .build())
                            .build()
                    )
                    .optionalComplexValueObject(
                        MyComplexValueObject
                            .builder()
                            .mandatoryText("E2OComplMandatText")
                            .optionalText("E2OComplOptText")
                            .mandatorySimpleValueObject(
                                MySimpleValueObject
                                    .builder()
                                    .value("E2OComSimMandatText")
                                    .build())
                            .optionalSimpleValueObject(MySimpleValueObject
                                .builder()
                                .value("E2OComSimOptText")
                                .build())
                            .build()
                    )
                    .complexValueObjectList(newArrayListOf(
                        MyComplexValueObject
                            .builder()
                            .mandatoryText("EComplListText1")
                            .optionalText("EComplListText1")
                            .mandatorySimpleValueObject(
                                MySimpleValueObject
                                    .builder()
                                    .value("EComListText1")
                                    .build())
                            .optionalSimpleValueObject(MySimpleValueObject
                                .builder()
                                .value("EComListSimText1")
                                .build())
                            .optionalLong(88L)
                            .build(),
                        MyComplexValueObject
                            .builder()
                            .mandatoryText("EComplListText2")
                            .optionalText("EComplListText2")
                            .mandatorySimpleValueObject(
                                MySimpleValueObject
                                    .builder()
                                    .value("EComListText2")
                                    .build())
                            .build()))
                    .build()
            )
            .refValueObject(RefValueObject
                .builder()
                .optionalRef(new RefAggId(1L))
                .mandatoryText("mandatVoText")
                .build())
            .optionalRefId(new RefAggId(1L))
            .refValueObjectList(newArrayListOf(
                RefValueObject
                    .builder()
                    .mandatoryText("Ref1")
                    .optionalRef(new RefAggId(1L))
                    .build(),
                RefValueObject
                    .builder()
                    .mandatoryText("Ref2")
                    .build()
            ))
            .build();
    }

    public static RecordTest buildRecordTest() {
        RecordTest recordTest = RecordTest
            .builder()
            .id(new RecordTestId(1l))
            .myValue("Vlue")
            .myVo(
                RecordVo
                    .builder()
                    .value1("v1")
                    .value2(22l)
                    .build()
            )
            .myVoList(newArrayListOf(
                RecordVo
                    .builder()
                    .value1("v1_1")
                    .value2(23l)
                    .build(),
                RecordVo
                    .builder()
                    .value1("v1_2")
                    .value2(24l)
                    .build()

            ))
            .build();
        return recordTest;
    }

    public static RefAgg buildRefAgg() {
        return RefAgg
            .builder()
            .id(new RefAggId(1L))
            .mandatoryText("mandat")
            .optionalText("opt")
            .build();
    }

    public static TestRootTemporal buildTestRootTemporal() {
        return buildTestRootTemporal(OffsetDateTime.now());
    }

    public static TestRootTemporal buildTestRootTemporal(OffsetDateTime now) {
        TestRootTemporal t = TestRootTemporal.
            builder()
            .id(new TestRootTemporalId(1l))
            .localDate(now.toLocalDate())
            .localDateTime(now.toLocalDateTime())
            .localTime(now.toLocalTime())
            .monthDay(MonthDay.from(now))
            .myCalendar(GregorianCalendar.from(now.toZonedDateTime()))
            .myDate(Date.from(now.toInstant()))
            .offsetDateTime(now)
            .myInstant(now.toInstant())
            .offsetTime(now.toOffsetTime())
            .myYear(Year.from(now))
            .yearMonth(YearMonth.from(now))
            .zonedDateTime(now.toZonedDateTime())
            .build();
        return t;
    }

    public static TreeRoot buildTreeOnlyRoot() {
        return TreeRoot.builder()
            .id(new TreeRootId(1L))
            .build();
    }

    public static TreeRoot buildTreeLevel1() {
        return TreeRoot.builder()
            .id(new TreeRootId(1L))
            .directChildNodes(newArrayListOf(
                TreeNode.builder()
                    .id(new TreeNodeId(2L))
                    .rootId(new TreeRootId(1L))
                    .nodeName("TopLevelChild1")
                    .build())
            )
            .build();
    }

    public static TreeRoot buildTreeLevel2() {
        return TreeRoot.builder()
            .id(new TreeRootId(1L))
            .directChildNodes(newArrayListOf(
                TreeNode.builder()
                    .id(new TreeNodeId(2L))
                    .rootId(new TreeRootId(1L))
                    .nodeName("TopLevelChild1")
                    .build(),
                TreeNode.builder()
                    .id(new TreeNodeId(3L))
                    .rootId(new TreeRootId(1L))
                    .nodeName("TopLevelChild2")
                    .childNodes(newArrayListOf(
                        TreeNode.builder()
                            .id(new TreeNodeId(4L))
                            .parentNodeId(new TreeNodeId(3L))
                            .nodeName("TestChildLevel2_2_2")
                            .build())
                    )
                    .build())
            )
            .build();

    }

    public static TreeRoot buildTreeLevel3() {
        return TreeRoot.builder()
            .id(new TreeRootId(1L))
            .directChildNodes(
                newArrayListOf(
                    TreeNode.builder()
                        .id(new TreeNodeId(2L))
                        .rootId(new TreeRootId(1L))
                        .nodeName("TopLevelChild1")
                        .childNodes(
                            newArrayListOf(
                                TreeNode.builder()
                                    .id(new TreeNodeId(5L))
                                    .parentNodeId(new TreeNodeId(2L))
                                    .nodeName("TestChildLevel2_1_1")
                                    .build()
                            )
                        )
                        .build(),
                    TreeNode.builder()
                        .id(new TreeNodeId(3L))
                        .rootId(new TreeRootId(1L))
                        .nodeName("TopLevelChild2")
                        .childNodes(
                            newArrayListOf(
                                TreeNode.builder()
                                    .id(new TreeNodeId(7L))
                                    .parentNodeId(new TreeNodeId(3L))
                                    .nodeName("TestChildLevel2_2_2")
                                    .childNodes(
                                        newArrayListOf(
                                            TreeNode.builder()
                                                .id(new TreeNodeId(8L))
                                                .parentNodeId(new TreeNodeId(7L))
                                                .nodeName("TestChildLevel3_2_2_2_1")
                                                .build()
                                        )
                                    )
                                    .build()
                            )
                        )
                        .build()
                )
            )
            .build();
    }

    public static TestRootOneToOneVoDedicated buildOneToOneVoDedicatedOnlyRoot() {
        return TestRootOneToOneVoDedicated.builder()
            .id(new TestRootOneToOneVoDedicatedId(1L))
            .name("TestRoot")
            .build();
    }

    public static VoAggregateTwoLevel buildVoAggregateTwoLevel() {
        return VoAggregateTwoLevel.builder()
            .id(new VoAggregateTwoLevelId(1L))
            .levelOne(VoLevelOne.builder()
                .first(VoLevelTwoA.builder().text("FIRST").build())
                .second(VoLevelTwoA.builder().text("SECOND").build())
                .third(VoLevelTwoB.builder().bool(true).build())
                .build()
            )
            .build();
    }

    public static TestRootOneToOneVoDedicated buildOneToOneVoDedicatedComplete() {
        return TestRootOneToOneVoDedicated.builder()
            .id(new TestRootOneToOneVoDedicatedId(1L))
            .name("TestRoot")
            .vo(VoDedicated.builder()
                .name("TestVo")
                .build())
            .build();
    }

    public static VoAggregatePrimitive buildVoPrimitiveEmpty() {
        return VoAggregatePrimitive.builder()
            .id(new VoAggregatePrimitiveId(1l))
            .build();
    }

    public static VoAggregatePrimitive buildVoPrimitiveComplete() {
        return VoAggregatePrimitive.builder()
            .id(new VoAggregatePrimitiveId(2l))
            .simple(SimpleVoPrimitive.builder().val(11l).build())
            .complex(ComplexVoPrimitive.builder()
                .num(1l)
                .val(11l)
                .build())
            .nested(NestedVoPrimitive
                .builder()
                .simple(SimpleVoPrimitive.builder()
                    .val(11l)
                    .build())
                .complex(ComplexVoPrimitive
                    .builder()
                    .val(11l)
                    .num(2l)
                    .build())
                .build())
            .recordMappedSimple(
                SimpleVoPrimitive.builder().val(11l).build()
            )
            .recordMappedComplex(ComplexVoPrimitive.builder()
                .num(3l)
                .val(11l)
                .build()
            )
            .recordMappedNested(NestedVoPrimitive
                .builder()
                .simple(SimpleVoPrimitive.builder()
                    .val(11l)
                    .build())
                .complex(ComplexVoPrimitive
                    .builder()
                    .val(11l)
                    .num(4l)
                    .build())
                .build())
            .optionalSimple(SimpleVoPrimitive.builder().val(7).build())
            .optionalComplex(ComplexVoPrimitive
                .builder()
                .val(111l)
                .num(44l)
                .build())
            .optionalNested(NestedVoPrimitive
                .builder()
                .simple(SimpleVoPrimitive.builder()
                    .val(88l)
                    .build())
                .complex(ComplexVoPrimitive
                    .builder()
                    .val(99l)
                    .num(111l)
                    .build())
                .build())
            .build();
    }

    public static VoAggregateNested buildVoNestedEmpty() {
        return VoAggregateNested.builder()
            .id(new VoAggregateNestedId(1l))
            .build();
    }

    public static VoAggregateNested buildVoNestedComplete() {
        return VoAggregateNested.builder()
            .id(new VoAggregateNestedId(2l))
            .nestedEnumSingleValued(NestedEnumSingleValued.builder().enumValue(MyEnum.A).build())
            .nestedSimpleVo(NestedSimpleVo.builder().nested(
                tests.shared.persistence.domain.valueobjectsNested.SimpleVo.builder().val(9l).build()).build())
            .nestedId(NestedId.builder().idRef(new VoAggregateNestedId(55l)).build())
            .nestedEnumSingleValuedList(List.of(NestedEnumSingleValued.builder().enumValue(MyEnum.B).build()))
            .nestedSimpleVoList(List.of(NestedSimpleVo.builder().nested(
                tests.shared.persistence.domain.valueobjectsNested.SimpleVo.builder().val(90l).build()).build()))
            .nestedIdList(List.of(NestedId.builder().idRef(new VoAggregateNestedId(550l)).build()))
            .build();
    }

    public static TestRootUuid buildTestRootUuidMin() {
        return TestRootUuid.builder()
            .id(new TestRootUuid.TestRootUuidId(UUID.randomUUID()))
            .name("TestRootUuidMin")
            .build();
    }

    public static TestRootUuid buildTestRootUuidMax() {
        return TestRootUuid.builder()
            .id(new TestRootUuid.TestRootUuidId(UUID.randomUUID()))
            .name("TestRootUuidMin")
            .voList(newArrayListOf(TestVoUuid.builder().name("A").build(), TestVoUuid.builder().name("B").build()))
            .build();
    }

    public static RootIdEnumList buildRootIdEnumListOnlyRoot(){
        var r = RootIdEnumList
            .builder()
            .id(new RootIdEnumListId(1l))
            .name("OnlyRoot")
            .build();
        return r;
    }

    public static RootIdEnumList buildRootIdEnumListWithEntity(){
        var r = RootIdEnumList
            .builder()
            .id(new RootIdEnumListId(1l))
            .name("WithEntity")
            .entity(
                new EntityIdEnumList(
                    new EntityIdEnumList.EntityIdEnumListId(1l),
                    1l,
                    newArrayListOf(tests.shared.persistence.domain.oneToManyIdentityEnum.MyEnum.TWO),
                    newArrayListOf(new MyId(44L)),
                    null
                )
            )
            .build();
        return r;
    }

    public static RootIdEnumList buildRootIdEnumListComplete(){
        var r = RootIdEnumList
            .builder()
            .id(new RootIdEnumListId(1l))
            .name("Complete")
            .enumList(newArrayListOf(tests.shared.persistence.domain.oneToManyIdentityEnum.MyEnum.ONE,
                tests.shared.persistence.domain.oneToManyIdentityEnum.MyEnum.TWO))
            .idList(newArrayListOf(new MyId(1l), new MyId(2l)))
            .entity(
                new EntityIdEnumList(
                    new EntityIdEnumList.EntityIdEnumListId(1l),
                    1l,
                    newArrayListOf(tests.shared.persistence.domain.oneToManyIdentityEnum.MyEnum.TWO),
                    newArrayListOf(new MyId(44L)),
                    null
                )
            )
            .build();
        return r;
    }

    public static RootIdEnumList buildRootIdEnumListWithDuplicates(){
        var r = RootIdEnumList
            .builder()
            .id(new RootIdEnumListId(1l))
            .name("Duplicates")
            .enumList(newArrayListOf(
                tests.shared.persistence.domain.oneToManyIdentityEnum.MyEnum.ONE,
                tests.shared.persistence.domain.oneToManyIdentityEnum.MyEnum.ONE,
                tests.shared.persistence.domain.oneToManyIdentityEnum.MyEnum.TWO))
            .idList(newArrayListOf(new MyId(7l), new MyId(7l), new MyId(9l)))
            .build();
        return r;
    }

    public static RootIdEnumList buildRootIdEnumListWithUuidIds(){
        var r = RootIdEnumList
            .builder()
            .id(new RootIdEnumListId(1l))
            .name("UuidIds")
            .uuidIdList(newArrayListOf(
                new tests.shared.persistence.domain.oneToManyIdentityEnum.MyUuidId(
                    UUID.fromString("11111111-1111-1111-1111-111111111111")),
                new tests.shared.persistence.domain.oneToManyIdentityEnum.MyUuidId(
                    UUID.fromString("22222222-2222-2222-2222-222222222222"))
            ))
            .build();
        return r;
    }

    public static RootIdEnumList buildRootIdEnumListWithValueWithListsList(){
        var r = RootIdEnumList
            .builder()
            .id(new RootIdEnumListId(1l))
            .name("ValueWithListsList")
            .valueWithListsList(newArrayListOf(
                new ValueWithLists(
                    newArrayListOf(tests.shared.persistence.domain.oneToManyIdentityEnum.MyEnum.ONE),
                    newArrayListOf(new MyId(10l))),
                new ValueWithLists(
                    newArrayListOf(
                        tests.shared.persistence.domain.oneToManyIdentityEnum.MyEnum.TWO,
                        tests.shared.persistence.domain.oneToManyIdentityEnum.MyEnum.TWO),
                    newArrayListOf(new MyId(20l), new MyId(21l)))
            ))
            .build();
        return r;
    }

    @SafeVarargs
    public static <T> List<T> newArrayListOf(final T... p) {
        return Stream.of(p).collect(Collectors.toList());

    }

}
