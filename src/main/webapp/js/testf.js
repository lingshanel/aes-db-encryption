// DB 데이터 선택 화면의 체크박스 상태를 관리하는 스크립트
// 셀 선택, 컬럼 전체 선택, 선택 개수 표시, 선택 초기화 기능을 담당한다.
(function() {
	// 실제 데이터 값마다 표시되는 셀 체크박스
	var checkboxes = document.querySelectorAll('.aes-cell-checkbox');
	// 각 컬럼 제목에 표시되는 전체 선택 체크박스
	var columnCheckboxes = document
		.querySelectorAll('.aes-column-checkbox');
	// 현재 선택된 값의 개수를 표시하는 영역
	var count = document.getElementById('selected-count');
	// 모든 선택을 해제하는 버튼
	var reset = document.getElementById('selection-reset');

	// 암호화 실행 버튼
	var encryptButton = document.getElementById('crypto-encrypt');
	var decryptButton = document.getElementById('crypto-decrypt');

	// 현재 화면에서 선택된 테이블명
	var tableNameInput = document.querySelector(
		'#crypto-selection-form input[name="tableName"]'
	);

	// 전체 선택된 컬럼이 있는 경우에만 실행 버튼 활성화
	function updateActionButtons() {
		var hasSelectedColumn = false;

		for (var i = 0; i < columnCheckboxes.length; i++) {
			if (columnCheckboxes[i].checked) {
				hasSelectedColumn = true;
				break;
			}
		}

		if (encryptButton) {
			encryptButton.disabled = !hasSelectedColumn;
		}

		if (decryptButton) {
			decryptButton.disabled = !hasSelectedColumn;
		}
	}


	// 전체 선택된 컬럼명을 API 요청용 배열로 반환
	function getSelectedColumns() {
		var columns = [];

		for (var i = 0; i < columnCheckboxes.length; i++) {
			if (columnCheckboxes[i].checked) {
				columns.push(
					columnCheckboxes[i].getAttribute('data-column')
				);
			}
		}

		return columns;
	}// getSelectedColumns 함수 종료

	function buildCryptoRequest(operation) {
		return {
			tableName: tableNameInput ? tableNameInput.value : '',
			columns: getSelectedColumns(),
			operation: operation
		};
	}

	// 암호화 또는 복호화 REST API 호출
	function executeCrypto(operation) {
		var requestData = buildCryptoRequest(operation);

		if (requestData.columns.length === 0) {
			alert('암복호화할 컬럼을 선택해 주세요.');
			return;
		}

		// 중복 요청 방지
		encryptButton.disabled = true;
		decryptButton.disabled = true;

		fetch('api/crypto/process.do', {
			method: 'POST',
			headers: {
				'Content-Type': 'application/json'
			},
			body: JSON.stringify(requestData)
		})
			.then(function(response) {
				return response.json().then(function(data) {
					return {
						ok: response.ok,
						data: data
					};
				});
			})
			.then(function(result) {
				if (!result.ok || !result.data.success) {
					throw new Error(
						result.data.message || '암복호화 처리에 실패했습니다.'
					);
				}

				alert(
					result.data.message
					+ '\n변경된 행: '
					+ result.data.updatedCount
				);

				// 현재 tableName 쿼리를 유지한 채 test.do 다시 조회
				window.location.reload();
			})
			.catch(function(error) {
				alert(error.message);
				updateActionButtons();
			});
	}



	// 전달받은 컬럼명에 해당하는 선택 가능한 셀 체크박스만 반환한다.
	// NULL 값처럼 disabled 상태인 체크박스는 전체 선택 대상에서 제외한다.
	function getColumnCells(columnName) {
		var cells = [];

		for (var i = 0; i < checkboxes.length; i++) {
			if (!checkboxes[i].disabled
				&& checkboxes[i].getAttribute('data-column') === columnName) {
				cells.push(checkboxes[i]);
			}
		}

		return cells;
	}

	// 셀 선택 상태를 기준으로 컬럼 전체 선택 체크박스의 상태를 맞춘다.
	// 전체 선택이면 checked, 일부 선택이면 indeterminate 상태가 된다.
	function syncColumnCheckbox(columnName) {
		var cells = getColumnCells(columnName);
		var selectedCount = 0;
		var columnCheckbox = null;

		for (var i = 0; i < columnCheckboxes.length; i++) {
			if (columnCheckboxes[i].getAttribute('data-column') === columnName) {
				columnCheckbox = columnCheckboxes[i];
				break;
			}
		}

		if (!columnCheckbox) {
			return;
		}

		for (var j = 0; j < cells.length; j++) {
			if (cells[j].checked) {
				selectedCount++;
			}
		}

		columnCheckbox.checked = cells.length > 0
			&& selectedCount === cells.length;
		columnCheckbox.indeterminate = selectedCount > 0
			&& selectedCount < cells.length;
		columnCheckbox.disabled = cells.length === 0;
	}

	// 현재 선택된 셀의 총개수를 화면에 표시한다.
	function updateSelection() {
		var selected = document
			.querySelectorAll('.aes-cell-checkbox:checked');
		if (count) {
			count.textContent = selected.length;
		}

		updateActionButtons();
	}

	// 사용자가 개별 셀을 선택하거나 해제했을 때 실행한다.
	// 해당 컬럼의 전체 선택 상태와 전체 선택 개수를 함께 갱신한다.
	for (var i = 0; i < checkboxes.length; i++) {
		checkboxes[i].addEventListener('change', function() {
			syncColumnCheckbox(this.getAttribute('data-column'));
			updateSelection();
		});
	}

	// 컬럼 제목의 전체 선택 체크박스를 누르면 해당 컬럼의 셀을 모두 선택하거나 해제한다.
	for (var j = 0; j < columnCheckboxes.length; j++) {
		columnCheckboxes[j].addEventListener('change',
			function() {
				var cells = getColumnCells(this
					.getAttribute('data-column'));

				for (var k = 0; k < cells.length; k++) {
					cells[k].checked = this.checked;
				}

				this.indeterminate = false;
				updateSelection();
			});

		syncColumnCheckbox(columnCheckboxes[j]
			.getAttribute('data-column'));
	}

	// 암호화 버튼 클릭 시 ENCRYPT 요청
	if (encryptButton) {
		encryptButton.addEventListener('click', function() {
			executeCrypto('ENCRYPT');
		});
	}

	// 복호화 버튼 클릭 시 DECRYPT 요청
	if (decryptButton) {
		decryptButton.addEventListener('click', function() {
			executeCrypto('DECRYPT');
		});
	}

	// 선택 초기화 버튼을 누르면 셀과 컬럼 체크박스의 선택 상태를 모두 해제한다.
	if (reset) {
		reset.addEventListener('click', function() {
			for (var k = 0; k < checkboxes.length; k++) {
				checkboxes[k].checked = false;
			}

			for (var l = 0; l < columnCheckboxes.length; l++) {
				columnCheckboxes[l].checked = false;
				columnCheckboxes[l].indeterminate = false;
			}

			updateSelection();
		});
	}
	updateSelection();
}());
