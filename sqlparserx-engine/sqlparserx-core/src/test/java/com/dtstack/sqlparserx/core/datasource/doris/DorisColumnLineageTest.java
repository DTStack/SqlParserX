/*
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements.  See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership.  The ASF licenses this file
 * to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 * with the License.  You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.dtstack.sqlparserx.core.datasource.doris;

import com.dtstack.sqlparserx.core.common.BaseColumnLineageAnalyzerTest;
import com.dtstack.sqlparserx.core.parser.ISqlParser;
import com.dtstack.sqlparserx.core.parser.SqlParserFactory;
import com.dtstack.sqlparserx.core.parser.base.lineage.column.Column;
import com.dtstack.sqlparserx.core.parser.base.lineage.column.ColumnLineageResult;

import com.alibaba.druid.DbType;
import org.junit.Test;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;

public class DorisColumnLineageTest extends BaseColumnLineageAnalyzerTest {

    private final ISqlParser sqlParser = SqlParserFactory.getSqlParser(DbType.doris);
    private String sqlTxtName = "DorisColumnLineageTest.txt";

    @Override
    public String getSqlTestPath() {
        return "/core/datasource/doris/";
    }

    @Test
    public void test_01_insert() {
        String sql = readSqlByIndex(sqlTxtName, 1);
        Map<String, List<Column>> tableColumnsMap = new HashMap<String, List<Column>>() {
            {
                this.put("wwz_0122",
                        Arrays.asList(new Column("id", 0), new Column("name", 1)));
            }
        };
        ColumnLineageResult result = sqlParser.parseColumnLineages(sql, tableColumnsMap);
        Map<String, List<ColumnLineageResult.ColumnRelation>> relations = result.getColumnRelations();
        assertEquals(2, relations.size());
        assertRelation(relations, "wwz_0111.id", "wwz_0122.id");
        assertRelation(relations, "wwz_0111.name", "wwz_0122.name");
    }

    @Test
    public void test_02_insert_allcolumns() {
        String sql = readSqlByIndex(sqlTxtName, 2);
        Map<String, List<Column>> tableColumnsMap = new HashMap<String, List<Column>>() {
            {
                this.put("wwz_012",
                        Arrays.asList(new Column("id", 0), new Column("name", 1)));
            }
        };
        ColumnLineageResult result = sqlParser.parseColumnLineages(sql, tableColumnsMap);
        Map<String, List<ColumnLineageResult.ColumnRelation>> relations = result.getColumnRelations();
        assertEquals(2, relations.size());
        assertRelation(relations, "wwz_011.id", "wwz_012.id");
        assertRelation(relations, "wwz_011.name", "wwz_012.name");
    }

    @Test
    public void test_03_insert_overwrite() {
        String sql = readSqlByIndex(sqlTxtName, 3);
        Map<String, List<Column>> tableColumnsMap = new HashMap<String, List<Column>>() {
            {
                this.put("wwz_012",
                        Arrays.asList(new Column("id", 0), new Column("name", 1)));
                this.put("wwz_013",
                        Arrays.asList(new Column("id", 0), new Column("name", 1)));
            }
        };
        ColumnLineageResult result = sqlParser.parseColumnLineages(sql, tableColumnsMap);
        Map<String, List<ColumnLineageResult.ColumnRelation>> relations = result.getColumnRelations();
        assertEquals(2, relations.size());
        assertEquals(4, result.getColumnLineages().size());
        assertRelation(relations, "wwz_011.id", "wwz_012.id");
        assertRelation(relations, "wwz_011.name", "wwz_012.name");
        assertRelation(relations, "wwz_011.name", "wwz_013.name");
        assertRelation(relations, "wwz_011.name", "wwz_013.name");
    }

    @Test
    public void test_04_insert_overwrite() {
        String sql = readSqlByIndex(sqlTxtName, 4);
        Map<String, List<Column>> tableColumnsMap = new HashMap<String, List<Column>>() {
            {
                this.put("t1",
                        Arrays.asList(new Column("id1", 0), new Column("name1", 1)));
                this.put("t2",
                        Arrays.asList(new Column("ID", 0), new Column("NAME", 1)));
            }
        };
        ColumnLineageResult result = sqlParser.parseColumnLineages(sql, tableColumnsMap);
        Map<String, List<ColumnLineageResult.ColumnRelation>> relations = result.getColumnRelations();
        assertEquals(2, relations.size());
        assertEquals(2, result.getColumnLineages().size());
        // 目前针对目标表的字段列名以SQL中的字段为准，而不是以表中的字段为准
        assertRelation(relations, "t1.id1", "t2.id");
        assertRelation(relations, "t1.name1", "t2.name");
    }

    @Test
    public void test_05_insert_overwrite() {
        String sql = readSqlByIndex(sqlTxtName, 5);
        ColumnLineageResult result = sqlParser.parseColumnLineages(sql, new HashMap<>());
        Map<String, List<ColumnLineageResult.ColumnRelation>> relations = result.getColumnRelations();
        assertEquals(30, relations.size());
        assertEquals(30, result.getColumnLineages().size());
        // 目前针对目标表的字段列名以SQL中的字段为准，而不是以表中的字段为准
        assertRelation(relations, "dim.dim_growth_activity_activity_channel_df.activity_channel_id",
                "ods.ods_growth_adjust_activity_channel_hf.id");
        assertRelation(relations, "dim.dim_growth_activity_activity_channel_df.activity_id",
                "ods.ods_growth_adjust_activity_channel_hf.activity_id");
        assertRelation(relations, "dim.dim_growth_activity_activity_channel_df.activity_name",
                "dim.dim_growth_activity_activity_info_df.activity_name");
        assertRelation(relations, "dim.dim_growth_activity_activity_channel_df.activity_status",
                "dim.dim_growth_activity_activity_info_df.activity_status");
        assertRelation(relations, "dim.dim_growth_activity_activity_channel_df.ch_type",
                "dim.dim_growth_activity_channel_info_df.ch_type");
        assertRelation(relations, "dim.dim_growth_activity_activity_channel_df.first_ch_name",
                "dim.dim_growth_activity_channel_info_df.first_ch_name");
        assertRelation(relations, "dim.dim_growth_activity_activity_channel_df.first_ch_sign",
                "ods.ods_growth_adjust_activity_channel_hf.first_ch");
        assertRelation(relations, "dim.dim_growth_activity_activity_channel_df.second_ch_name",
                "dim.dim_growth_activity_channel_info_df.second_ch_name");
        assertRelation(relations, "dim.dim_growth_activity_activity_channel_df.second_ch_sign",
                "ods.ods_growth_adjust_activity_channel_hf.second_ch");
        assertRelation(relations, "dim.dim_growth_activity_activity_channel_df.third_ch_name",
                "dim.dim_growth_activity_channel_info_df.third_ch_name");
        assertRelation(relations, "dim.dim_growth_activity_activity_channel_df.third_ch_sign",
                "ods.ods_growth_adjust_activity_channel_hf.third_ch");
        assertRelation(relations, "dim.dim_growth_activity_activity_channel_df.ch",
                "ods.ods_growth_adjust_activity_channel_hf.ch");
        assertRelation(relations, "dim.dim_growth_activity_activity_channel_df.activity_type",
                "dim.dim_growth_activity_activity_info_df.activity_type");
        assertRelation(relations, "dim.dim_growth_activity_activity_channel_df.activity_type_name",
                "dim.dim_growth_activity_activity_info_df.activity_type_name");
        assertRelation(relations, "dim.dim_growth_activity_activity_channel_df.preview_url",
                "dim.dim_growth_activity_activity_info_df.preview_url");
        assertRelation(relations, "dim.dim_growth_activity_activity_channel_df.activity_url",
                "dim.dim_growth_activity_activity_info_df.activity_url");
        assertRelation(relations, "dim.dim_growth_activity_activity_channel_df.business_id",
                "dim.dim_growth_activity_activity_info_df.business_id");
        assertRelation(relations, "dim.dim_growth_activity_activity_channel_df.business_name",
                "dim.dim_growth_activity_activity_info_df.business_name");
        assertRelation(relations, "dim.dim_growth_activity_activity_channel_df.reward_amt",
                "dim.dim_growth_activity_activity_info_df.reward_amt");
        assertRelation(relations, "dim.dim_growth_activity_activity_channel_df.activity_begin_time",
                "dim.dim_growth_activity_activity_info_df.activity_begin_time");
        assertRelation(relations, "dim.dim_growth_activity_activity_channel_df.activity_end_time",
                "dim.dim_growth_activity_activity_info_df.activity_end_time");
        assertRelation(relations, "dim.dim_growth_activity_activity_channel_df.register_begin_time",
                "dim.dim_growth_activity_activity_info_df.register_begin_time");
        assertRelation(relations, "dim.dim_growth_activity_activity_channel_df.register_end_time",
                "dim.dim_growth_activity_activity_info_df.register_end_time");
        assertRelation(relations, "dim.dim_growth_activity_activity_channel_df.create_user_id",
                "dim.dim_growth_activity_activity_info_df.create_user_id");
        assertRelation(relations, "dim.dim_growth_activity_activity_channel_df.create_user_name",
                "dim.dim_growth_activity_activity_info_df.create_user_name");
        assertRelation(relations, "dim.dim_growth_activity_activity_channel_df.source_system_id",
                "dim.dim_growth_activity_activity_info_df.source_system_id");
        assertRelation(relations, "dim.dim_growth_activity_activity_channel_df.source_system_name",
                "dim.dim_growth_activity_activity_info_df.source_system_name");
        assertRelation(relations, "dim.dim_growth_activity_activity_channel_df.source_system_create_user_id",
                "dim.dim_growth_activity_activity_info_df.source_system_create_user_id");
        assertRelation(relations, "dim.dim_growth_activity_activity_channel_df.source_system_create_user_name",
                "dim.dim_growth_activity_activity_info_df.source_system_create_user_name");
        assertRelation(relations, "dim.dim_growth_activity_activity_channel_df.source_system_business_type",
                "dim.dim_growth_activity_activity_info_df.source_system_business_type");
    }

    @Test
    public void test_06_insert() {
        String sql = readSqlByIndex(sqlTxtName, 6);
        ColumnLineageResult result = sqlParser.parseColumnLineages(sql, new HashMap<>());
        Map<String, List<ColumnLineageResult.ColumnRelation>> relations = result.getColumnRelations();
        assertEquals(2, relations.size());
        assertRelation(relations, "new_table.id", "table1.id");
        assertRelation(relations, "new_table.name", "table1.name");
    }

    @Test
    public void test_07_insert() {
        String sql = readSqlByIndex(sqlTxtName, 7);
        ColumnLineageResult result = sqlParser.parseColumnLineages(sql, new HashMap<>());
        Map<String, List<ColumnLineageResult.ColumnRelation>> relations = result.getColumnRelations();
        assertEquals(2, relations.size());
        assertRelation(relations, "new_table.id", "table1.id");
        assertRelation(relations, "new_table.name", "table1.name");
        assertRelation(relations, "new_table.id", "table2.id");
        assertRelation(relations, "new_table.name", "table2.name");
    }

    @Test
    public void test_08_insert() {
        String sql = readSqlByIndex(sqlTxtName, 8);
        ColumnLineageResult result = sqlParser.parseColumnLineages(sql, new HashMap<>());
        Map<String, List<ColumnLineageResult.ColumnRelation>> relations = result.getColumnRelations();
        assertEquals(2, relations.size());
        assertRelation(relations, "new_table.id", "table1.id");
        assertRelation(relations, "new_table.name", "table1.name");
    }

    @Test
    public void test_09_insert() {
        String sql = readSqlByIndex(sqlTxtName, 9);
        ColumnLineageResult result = sqlParser.parseColumnLineages(sql, new HashMap<>());
        Map<String, List<ColumnLineageResult.ColumnRelation>> relations = result.getColumnRelations();
        assertEquals(2, relations.size());
        assertRelation(relations, "new_table.id", "table1.ID");
        assertRelation(relations, "new_table.name", "table1.NAME");
    }

    /**
     * 支持 SQLOver形式，如 select 字段中 字段为
     *  ROW_NUMBER() OVER (PARTITION BY b.customer_key ORDER BY a.is_basic_household DESC, a.updation_ts DESC) real_param2
     * @param
     * @return void
     */
    @Test
    public void test_10_insert() {
        String sql = readSqlByIndex(sqlTxtName, 10);
        ColumnLineageResult result = sqlParser.parseColumnLineages(sql, new HashMap<>());
        Map<String, List<ColumnLineageResult.ColumnRelation>> relations = result.getColumnRelations();
        assertEquals(2, relations.size());
        assertRelation(relations, "dw_dim.dim_lease_account_df.param1", "real_table.real_param1");
        assertRelation(relations, "dw_dim.dim_lease_account_df.param2", "real_table2.customer_key");
        assertRelation(relations, "dw_dim.dim_lease_account_df.param2", "real_table.is_basic_household");
        assertRelation(relations, "dw_dim.dim_lease_account_df.param2", "real_table.updation_ts");
    }

    /**
     * INSERT 未指定目标列时，应按目标表真实字段顺序映射，不能使用 SELECT 别名。
     */
    @Test
    public void test_11_insert_select_aliases_use_actual_target_columns() {
        String sql = readSqlByIndex(sqlTxtName, 11);
        Map<String, List<Column>> tableColumnsMap = new HashMap<>();
        tableColumnsMap.put("automation.dorissql_more_22_src",
                Arrays.asList(new Column("id", 0), new Column("name", 1)));
        tableColumnsMap.put("automation.dorissql_more_22_target",
                Arrays.asList(new Column("id", 0), new Column("name", 1)));

        ColumnLineageResult result = sqlParser.parseColumnLineages(sql, tableColumnsMap);
        Map<String, List<ColumnLineageResult.ColumnRelation>> relations = result.getColumnRelations();
        assertEquals(2, relations.size());
        assertEquals(2, result.getColumnLineages().size());
        assertRelation(relations, "automation.dorissql_more_22_target.id",
                "automation.dorissql_more_22_src.id");
        assertRelation(relations, "automation.dorissql_more_22_target.name",
                "automation.dorissql_more_22_src.name");
    }

}
