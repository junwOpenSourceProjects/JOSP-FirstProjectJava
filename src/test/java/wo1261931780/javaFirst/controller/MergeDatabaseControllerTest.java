package wo1261931780.javaFirst.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import wo1261931780.javaFirst.config.ShowResult;
import wo1261931780.javaFirst.entity.MergeDatabase;
import wo1261931780.javaFirst.service.MergeDatabaseService;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MergeDatabaseControllerTest {

	@Mock
	private MergeDatabaseService mergeDatabaseService;

	private MergeDatabaseController mergeDatabaseController;

	@BeforeEach
	void setUp() {
		mergeDatabaseController = new MergeDatabaseController();
		ReflectionTestUtils.setField(mergeDatabaseController, "mergeDatabaseService", mergeDatabaseService);
	}

	private Page<MergeDatabase> samplePage() {
		MergeDatabase record = new MergeDatabase();
		record.setRank(1);
		record.setStudentName("张三");
		Page<MergeDatabase> page = new Page<>(2, 10);
		page.setTotal(25);
		page.setRecords(List.of(record));
		return page;
	}

	@Test
	void showMePagePassesPaginationAndReturnsRecords() {
		when(mergeDatabaseService.page(any(Page.class))).thenReturn(samplePage());

		ShowResult<Page<MergeDatabase>> result = mergeDatabaseController.showMePage(10, 2);

		assertThat(result.getCode()).isEqualTo(1);
		assertThat(result.getData().getTotal()).isEqualTo(25);
		assertThat(result.getData().getRecords()).hasSize(1);
		assertThat(result.getData().getRecords().get(0).getStudentName()).isEqualTo("张三");
		ArgumentCaptor<Page<MergeDatabase>> captor = ArgumentCaptor.forClass(Page.class);
		verify(mergeDatabaseService).page(captor.capture());
		assertThat(captor.getValue().getSize()).isEqualTo(10);
		assertThat(captor.getValue().getCurrent()).isEqualTo(2);
	}

	@Test
	void delOneReturnsSuccessWhenRecordRemoved() {
		when(mergeDatabaseService.removeById(5)).thenReturn(true);

		ShowResult<String> result = mergeDatabaseController.delOne(5);

		assertThat(result.getCode()).isEqualTo(1);
		assertThat(result.getData()).isEqualTo("删除成功");
	}

	@Test
	void delOneReturnsErrorWhenRecordNotRemoved() {
		when(mergeDatabaseService.removeById(5)).thenReturn(false);

		ShowResult<String> result = mergeDatabaseController.delOne(5);

		assertThat(result.getCode()).isEqualTo(0);
		assertThat(result.getMsg()).isEqualTo("删除失败");
	}

	@Test
	void insertOneReturnsSuccessWhenSaveSucceeds() {
		MergeDatabase record = new MergeDatabase();
		record.setRank(1);
		record.setStudentName("张三");
		when(mergeDatabaseService.insertOrUpdate(record)).thenReturn(true);

		ShowResult<String> result = mergeDatabaseController.insertOne(record);

		assertThat(result.getCode()).isEqualTo(1);
		assertThat(result.getData()).isEqualTo("成功");
	}

	@Test
	void insertOneReturnsErrorWhenSaveFails() {
		MergeDatabase record = new MergeDatabase();
		record.setRank(1);
		when(mergeDatabaseService.insertOrUpdate(record)).thenReturn(false);

		ShowResult<String> result = mergeDatabaseController.insertOne(record);

		assertThat(result.getCode()).isEqualTo(0);
		assertThat(result.getMsg()).isEqualTo("失败");
		verify(mergeDatabaseService, never()).removeById(any());
	}
}
