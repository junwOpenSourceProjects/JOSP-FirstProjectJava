package wo1261931780.javaFirst.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import wo1261931780.javaFirst.dao.MergeDatabaseMapper;
import wo1261931780.javaFirst.entity.MergeDatabase;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MergeDatabaseServiceTest {

	@Mock
	private MergeDatabaseMapper mergeDatabaseMapper;

	private MergeDatabaseService mergeDatabaseServiceUnderTest;

	@BeforeEach
	void setUp() {
		mergeDatabaseServiceUnderTest = new MergeDatabaseService();
		ReflectionTestUtils.setField(mergeDatabaseServiceUnderTest, "baseMapper", mergeDatabaseMapper);
	}

	@Test
	void insertOrUpdateDelegatesToMapper() {
		MergeDatabase record = new MergeDatabase();
		record.setRank(1);
		when(mergeDatabaseMapper.insertOrUpdate(record)).thenReturn(true);

		assertThat(mergeDatabaseServiceUnderTest.insertOrUpdate(record)).isTrue();
		verify(mergeDatabaseMapper).insertOrUpdate(record);
	}

	@Test
	void batchInsertReturnsAffectedRows() {
		List<MergeDatabase> list = List.of(new MergeDatabase());
		when(mergeDatabaseMapper.batchInsert(list)).thenReturn(3);

		assertThat(mergeDatabaseServiceUnderTest.batchInsert(list)).isEqualTo(3);
	}

	@Test
	void updateBatchSelectiveReturnsAffectedRows() {
		List<MergeDatabase> list = List.of(new MergeDatabase());
		when(mergeDatabaseMapper.updateBatchSelective(list)).thenReturn(2);

		assertThat(mergeDatabaseServiceUnderTest.updateBatchSelective(list)).isEqualTo(2);
	}
}
