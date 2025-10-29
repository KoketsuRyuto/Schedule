/**
 * 
 */
$(function(){
	$(document).ready(function() {
	    updateScheduleVisibility();
	});
	
	$(document).ready(function() {
	    function toggleTodoSelect() {
	        if ($('#todoFlg').is(':checked')) {
	            $('#todoSelect').show().find('select').prop('disabled', false); // チェックされていれば表示
	            $('.type-select').prop('disabled', true);
	        } else {
	            $('#todoSelect').hide().find('select').prop('disabled', true); // チェックされていなければ非表示
	            $('.type-select').prop('disabled', false);
	        }
	    }
	
	    $('#todoFlg').change(toggleTodoSelect);
	    toggleTodoSelect();
	});
	
    $(document).on('mouseover', '.schedule', function(event) {
        const $content = $('.schedule-content');
	    const dataContent = $(this).data('content').replace(/\n/g, '<br>');
	    // 元の背景色とテキスト色を保持
	    $(this).data('original-bgcolor', $(this).css('background-color'));
	
	    // 画面の幅と高さを取得
	    const viewportWidth = $(window).width();
	    const viewportHeight = $(window).height();
	
	    // contentの幅と高さを取得
	    const contentWidth = $content.outerWidth();
	    const contentHeight = $content.outerHeight();
	
	    // マウスの位置を基にcontentの表示位置を計算
	    let leftPosition = event.clientX;
	    let topPosition = event.clientY + 10 + $(window).scrollTop();
	
	    // 右側にはみ出る場合、左側に余裕を持たせて表示
		if (leftPosition + contentWidth + 20 > viewportWidth) {
		    leftPosition -= contentWidth + 20;
		}
		
		// 下側にはみ出る場合、上側に余裕を持たせて表示
		if (topPosition + contentHeight + 20 > viewportHeight + $(window).scrollTop()) {
		    topPosition -= contentHeight + 20;
		}
		
		$(this).css({'background-color': '#c7c5c5', 'color': '#fff'});
		
        $content.html(dataContent).css({
            'display': 'block',
            'left': leftPosition + 'px',
            'top': topPosition + 'px'
        });
    });
    
    $(document).on('mouseout', '.schedule', function() {
		var color = $(this).closest('.table-cell').hasClass('not-this-month') ? 'gray' : '#000';
	    var originalBgColor = $(this).data('original-bgcolor');
	    
	    $(this).css({
	        'background-color': originalBgColor,
	        'color': color
	    });
	    
	    $('.schedule-content').hide();
    });
    
    /*---------------------------------------------------*/
    $(".userCheckBox").change(function() {
	    var userId = $(this).val();
	    var endpoint = $("form").attr("action") + "/user";
	    if ($(this).prop("checked")) {
	        sendCheckedRequest({userId: userId}, endpoint);
	    } else {
			if ($('.calendar-row').closest('.calendar').length > 0) {
				$(".calendar-row[data-id='" + userId + "']").remove();
				assignEvenRow();
            	updateScheduleVisibility();
			} else {
				$(".user" + userId).remove();
	        	updateScheduleVisibility();
			}
	    }
	});
	
	$('.todo-group input[type="checkbox"]').change(function() {
	    var endpoint = $("form").attr("action") + "/todo";
	    const userIds = getSelectedUserIds(); // 選択されたユーザーIDを取得
	    if ($(this).prop("checked")) {
			sendCheckedRequest({
		        userIds: userIds // 選択されたユーザーIDをリクエストデータに追加
		    }, endpoint);
		} else {
	        $('.schedule[data-flg="1"]').remove();
	        updateScheduleVisibility();
		}
	    
	});
	
	function getSelectedUserIds() {
	    var userIds = [];
	    $('.userCheckBox:checked').each(function() {
	        userIds.push($(this).val());
	    });
	    return userIds;
	}
	
	function sendCheckedRequest(data, endpoint) {
	    const csrfToken = $("*[name=_csrf]").val();
	    const date = $("#date2").val();
	    let requestData = {
	        date: date,
	        _csrf: csrfToken,
	        ...data // スプレッド構文で追加のデータを統合
	    };
	    $.ajax({
	        url: endpoint,
	        type: "POST",
	        contentType: 'application/json',
        	data: JSON.stringify(requestData), 
        	beforeSend: function(xhr) {
	            xhr.setRequestHeader('X-CSRF-TOKEN', csrfToken); 
	        },
	        success: function(response) {
	            var currentUrl = window.location.pathname;
	            if (currentUrl.endsWith('/calendar/monthly')) {
	                // calendar/monthlyの場合の処理
	                response.forEach(function(schedule) {
	                    var cellSelector = '.table-cell[data-date="' + schedule.date + '"]';
	                    var scheduleBox = $(cellSelector).find('.schedule-box');
	                    var scheduleDiv = createScheduleElement(schedule);
	                    insertScheduleElement(scheduleBox, scheduleDiv);
	                    updateScheduleVisibility();
	                });
	            } else if (currentUrl.endsWith('/calendar/weekly')) {
	                var user = response.user;
    				var schedules = response.schedules;
    				var weekDates = response.weekDates;
                    // 新しいカレンダー行を生成する
                    var $calendarRow = createCalendarRow(user, weekDates, schedules);
                    $(".calendar").append($calendarRow);
					
                    var $rows = $(".calendar-row").not(':first').get();
					$rows.sort(function(a, b) {
					    var idA = parseInt($(a).data('id'));
					    var idB = parseInt($(b).data('id'));
					    return idA - idB; // IDの昇順でソート
					});
					
					$.each($rows, function(index, row) {
					    $(".calendar").append(row);
					});
                    
                    assignEvenRow();
                    
                    updateScheduleVisibility();
	            }
	        }
	    });
	}
	
	function createCalendarRow(user, weekDates, scheduleList) {
	    var $calendarRow = $('<div>').addClass('calendar-row').attr('data-id', user.userId);
	    var $userCell = $('<div>').addClass('user-cell').text(user.lastName + ' ' + user.firstName);
	    $calendarRow.append($userCell);
	    
		weekDates.forEach(function(dayMap) {
	        var $dateCell = $('<div>').addClass('table-cell week-cell')
	            .attr('data-date', dayMap.date)
	            .attr('data-action', '/schedule')
	            .attr('id', dayMap.isHoliday ? 'holiday' : '');
	
	        var $scheduleBox = $('<div>').addClass('schedule-box');
	        $dateCell.append($scheduleBox);
	
	        // その日に対応するスケジュールがあるかチェック
	        var scheduleForDate = scheduleList.find(function(s) { return s.date === dayMap.date; });
	        if (scheduleForDate) {
	            var $scheduleElement = createScheduleElement({
	                userId: user.userId,
	                id: scheduleForDate.id,
	                content: scheduleForDate.content,
	                time: scheduleForDate.time,
	                todoFlg: scheduleForDate.todoFlg,
	                type: scheduleForDate.type,
	                title: scheduleForDate.title
	            });
	            $scheduleBox.append($scheduleElement);
	        }
	
	        $calendarRow.append($dateCell);
	    });
		
	    return $calendarRow;
	}
	
	function assignEvenRow() {
		$(".calendar-row").removeClass('even-row');
	    $(".calendar-row").each(function(index) {
	        if ((index + 1) % 2 === 0) {
	            $(this).addClass('even-row');
	        }
	    });
	}
    /*---------------------------------------------------*/
    $(document).on('dblclick', '.schedule', function() {
		const scheduleId = $(this).data("key");
		const userId = $(this).data("id");
		const sessionId = $("#sessionId").val();

	    if (userId == sessionId) {
	        const url = $(this).data("action");
	        $("#scheduleId").val(scheduleId);
	        $("form").attr("action", url);
	        $("form").submit();
	    } 
	});
	
	$(document).on('dblclick', '.schedule-box, .schedule-box *', function(e) {
	    e.stopPropagation();
	});
	
	$(document).on('dblclick', '.day-cell, .week-cell', function() {
		const currentUrl = window.location.pathname;
		const userId = $(this).closest('.calendar-row').data('id');
		const sessionId = $("#sessionId").val();
		const date = $(this).data("date")
        const url = $(this).data("action")
        
        if (currentUrl.endsWith('/calendar/weekly')) {
			if (userId == sessionId){
				$("#date").val(date);
		        $("form").attr("action", url);
		        $("form").submit();
			}
		} else {
			$("#date").val(date);
	        $("form").attr("action", url);
	        $("form").submit();
		}
	});
	/*---------------------------------------------------*/
    function updateScheduleVisibility() {
        var weekHeight = getWeekHeight();

        $('.table-row .day-cell, .calendar-row .week-cell').each(function() {
            var $cell = $(this);
            var $scheduleBox = $cell.find('.schedule-box');
            var scheduleHeight = calculateScheduleBoxHeight($scheduleBox);
            
        	$scheduleBox.children('.schedule').show();
            
            if (scheduleHeight > weekHeight) {
                hideExcessSchedules($scheduleBox, weekHeight);
            } else {
	            $scheduleBox.find('.additional-schedules').remove();
	        }
        });
    }

    function getWeekHeight() {
		var currentUrl = window.location.pathname;
    	
        if (currentUrl.endsWith('/calendar/weekly')) {
			var height = $('.calendar-row').first().outerHeight(true);
			return height - 25;
	    } else if (currentUrl.endsWith('/calendar/monthly')) {
	        // 月間表示の場合の計算ロジック
	        var calendarRows = document.querySelectorAll('.calendar-area .area-monthly .table-row');
	        if (calendarRows.length > 0) {
	            var averageHeight = Array.from(calendarRows).slice(1)
	                .reduce((total, row) => total + row.clientHeight, 0) / (calendarRows.length - 1);
	            return averageHeight - 70;
	        }
	    }
	    return 0;
	}

    function calculateScheduleBoxHeight($scheduleBox) {
        var totalHeight = 0;
        $scheduleBox.children('.schedule').each(function() {
            totalHeight += $(this).outerHeight(true);
        });
        return totalHeight;
    }

    function hideExcessSchedules($scheduleBox, weekHeight) {
        var accumulatedHeight = 0;
        var hiddenCount = 0;
        
        $scheduleBox.children('.schedule').each(function() {
            var $schedule = $(this);
            accumulatedHeight += $schedule.outerHeight(true);
            if (accumulatedHeight > weekHeight) {
                $schedule.hide();
                hiddenCount++;
            }
        });

        if (hiddenCount > 0) {
            $scheduleBox.find('.additional-schedules').remove();
            var $moreLink = $('<div>').addClass('additional-schedules')
                .text('その他' + hiddenCount + '件');
            $scheduleBox.append($moreLink);
        } else {
	        $scheduleBox.find('.additional-schedules').remove();
	    }
    }

    updateScheduleVisibility();
    $(window).resize(updateScheduleVisibility);

    $(document).on('click', '.additional-schedules', function(e) {
		e.stopPropagation();
        var $cell = $(this).closest('.day-cell, .week-cell');
        var hiddenSchedules = $cell.find('.schedule:hidden');
        var currentUrl = window.location.pathname;
        
        $('#popup-date').text($cell.data('day'));

        var $list = $('#hidden-schedules-list').empty();
        hiddenSchedules.each(function() {
            var userId = $(this).data('id');
	        var scheduleId = $(this).data('key');
	        var scheduleContent = $(this).data('content');
	        var scheduleTitle = $(this).html();
	        var scheduleTime = $(this).data('time');
	        var scheduleTodoFlg = $(this).data('flg');
	
			if (currentUrl.endsWith('/calendar/monthly')) {
				var scheduleColor = $(this).data('color');
				createScheduleElement({
					userId: userId,
					id: scheduleId,
			        content: scheduleContent,
			        time: scheduleTime,
            		todoFlg: scheduleTodoFlg,
			        color: scheduleColor,
			        title: scheduleTitle
				}).appendTo($list);
			} else if (currentUrl.endsWith('/calendar/weekly')) {
				var scheduleType = $(this).data('type');
				createScheduleElement({
					userId: userId,
					id: scheduleId,
			        content: scheduleContent,
			        time: scheduleTime,
            		todoFlg: scheduleTodoFlg,
			        type: scheduleType,
			        title: scheduleTitle
				}).appendTo($list);
			}
        });

	    const viewportWidth = $(window).width();
	    const viewportHeight = $(window).height();
	    
	    let leftPosition = e.clientX;
	    let topPosition = e.clientY + 10 + $(window).scrollTop();

	    const contentWidth = $('#schedule-popup').outerWidth();
	    const contentHeight = $('#schedule-popup').outerHeight();

	    if (leftPosition + contentWidth > viewportWidth) {
	        leftPosition -= contentWidth + 20; 
	    }

	    if (topPosition + contentHeight > viewportHeight + $(window).scrollTop()) {
	        topPosition = e.clientY - contentHeight - 10;
	    }

	    $('#schedule-popup').css({top: topPosition, left: leftPosition, display: 'block'});
    });
    
    $(document).on('mouseout', '#hidden-schedules-list .schedule', function() {
	    $(this).css({'background-color': '#b7f0ff', 'color': '#000'});
	    $('.schedule-content').hide();
	});
	
	// ポップアップ外をクリックしたときにポップアップを閉じる
	$(document).on('click', function(e) {
	    if (!$(e.target).closest('#schedule-popup, .additional-schedules').length) {
	        $('#schedule-popup').hide();
	    }
	});

    $('#popup-close-btn').on('click', function() {
        $('#schedule-popup').hide();
    });
    /*---------------------------------------------------*/
    // ドラッグ開始時にデータを設定
    var draggedElement = null; // ドラッグされた要素を保持するための変数
    var isCtrlPressed = false;
    
	$(document).on('dragstart', '.schedule', function(e) {
		draggedElement = this;
		isCtrlPressed = e.ctrlKey;
		const userId = $(this).data("id");
		const sessionId = $("#sessionId").val();
		if (userId == sessionId) {
			$(this).css({'background-color': '#b7f0ff', 'color': '#000', 'display': 'block'});
		    $('.schedule-content').hide();
		    e.originalEvent.dataTransfer.setData('text', JSON.stringify({
		        scheduleId: $(this).data('key'),
		        userId: $(this).data('id'),
		        isCtrlPressed: isCtrlPressed
		    }));
		}
	});
	
	// ドロップ領域に入った時の処理
	$('.day-cell, .week-cell').on('dragover', function(e) {
	    e.preventDefault();
	});
	
	$('.day-cell, .week-cell').on('drop', function(e) {
	    e.preventDefault();
	    var data = JSON.parse(e.originalEvent.dataTransfer.getData('text'));
	    var targetDate = $(this).data('date');
	    var $dropCell = $(this);
	    var dropCellUserId = $dropCell.closest('.calendar-row').data('id');
	    var currentUrl = window.location.pathname;
    
    	if (currentUrl.endsWith('/calendar/monthly')) {
			if (data.isCtrlPressed) {
	            duplicateSchedule(data.scheduleId, targetDate, $dropCell); 
	        } else {
	            updateScheduleInDB(data.scheduleId, targetDate, $dropCell);
	        }
	    } else if (currentUrl.endsWith('/calendar/weekly')) {
			if (data.userId == dropCellUserId) {
		        if (data.isCtrlPressed) {
		            duplicateSchedule(data.scheduleId, targetDate, $dropCell); 
		        } else {
		            updateScheduleInDB(data.scheduleId, targetDate, $dropCell);
		        }
		    } 
	    }
	    
	    updateScheduleVisibility();
	});
	
	function updateAdditionalSchedulesDisplay($cell) {
	    var $scheduleBox = $cell.find('.schedule-box');
	    var visibleSchedules = $scheduleBox.children('.schedule:visible').length;
	    var totalSchedules = $scheduleBox.children('.schedule').length;
	    var hiddenSchedules = totalSchedules - visibleSchedules;
	    var $additionalSchedules = $cell.find('.additional-schedules');
	
	    if (hiddenSchedules > 0) {
	        if ($additionalSchedules.length === 0) {
	            var $moreLink = $('<div>').addClass('additional-schedules').text('その他' + hiddenSchedules + '件');
	            $scheduleBox.append($moreLink);
	        } else {
	            $additionalSchedules.text('その他' + hiddenSchedules + '件');
	        }
	    } else {
	        $additionalSchedules.remove();
	        $('#schedule-popup').hide();
	        $('#hidden-schedules-list').empty();
	    }
	}
	
	function removeScheduleElement(scheduleId) {
	    var $originalSchedule = $('.schedule').filter(function() {
	        return $(this).data('key') === scheduleId;
	    });
	    var $originalCell = $originalSchedule.closest('.day-cell');
	    $originalSchedule.remove();
	    
	    updateAdditionalSchedulesDisplay($originalCell);
	}
	
	function addNewScheduleElement(scheduleData, $dropCell) {
		var currentUrl = window.location.pathname;
		let scheduleDiv;
		if (currentUrl.endsWith('/calendar/monthly')) {
			scheduleDiv = createScheduleElement({
							userId: scheduleData.userId,
							id: scheduleData.id,
					        content: scheduleData.content,
					        time: scheduleData.time,
                    		todoFlg: scheduleData.todoFlg,
					        color: scheduleData.color,
					        title: scheduleData.title
						})
		} else if (currentUrl.endsWith('/calendar/weekly')) {
			scheduleDiv = createScheduleElement({
							userId: scheduleData.userId,
							id: scheduleData.id,
					        content: scheduleData.content,
					        time: scheduleData.time,
                    		todoFlg: scheduleData.todoFlg,
					        type: scheduleData.type,
					        title: scheduleData.title
						})
		}
	    
    	var $scheduleBox = $dropCell.find('.schedule-box');
	    if ($scheduleBox.length === 0) {
	        $scheduleBox = $dropCell.closest('.day-cell, .week-cell').find('.schedule-box');
	    }
	    if ($scheduleBox.children('.schedule').length === 0) {
	        $scheduleBox.append(scheduleDiv);
	    } else {
	        insertScheduleElement($scheduleBox, scheduleDiv);
	    }
	}
	
	function updateScheduleInDB(scheduleId, targetDate, $dropCell) {
		const csrfToken = $("*[name=_csrf]").val();
	    $.ajax({
	        url: '/schedule/moveSchedule',
	        type: 'POST',
	        contentType: 'application/json',
	        data: JSON.stringify({ id: scheduleId, dateFrom: targetDate }),
	        beforeSend: function(xhr) {
	            xhr.setRequestHeader('X-CSRF-TOKEN', csrfToken); 
	        },
	        success: function(response) {
            	removeScheduleElement(scheduleId);
            	
	            addNewScheduleElement(response, $dropCell)
            	
            	if (draggedElement) {
	                $(draggedElement).remove();
	                draggedElement = null;
	            }
	            updateScheduleVisibility();
	        },
	        error: function() {
	            alert("スケジュールの移動に失敗しました。");
	        }
	    });
	}
	
	function duplicateSchedule(scheduleId, targetDate, $dropCell) {
	    const csrfToken = $("*[name=_csrf]").val();
	    $.ajax({
	        url: '/schedule/duplicateSchedule',
	        type: 'POST',
	        contentType: 'application/json',
	        data: JSON.stringify({ id: scheduleId, dateFrom: targetDate }),
	        beforeSend: function(xhr) {
	            xhr.setRequestHeader('X-CSRF-TOKEN', csrfToken);
	        },
	        success: function(response) {
	            addNewScheduleElement(response, $dropCell)
	            
            	updateScheduleVisibility();
	        },
	        error: function() {
	            alert("スケジュールの複製に失敗しました。");
	        }
	    });
	}
	/*---------------------------------------------------*/
    function createScheduleElement(scheduleData) {
		var currentUrl = window.location.pathname;
		if (currentUrl.endsWith('/calendar/monthly')) {
			return $('<div>').addClass('schedule user' + scheduleData.userId + ' ' + scheduleData.color)
		        .attr('data-key', scheduleData.id)
		        .attr('data-id', scheduleData.userId)
		        .attr('data-content', scheduleData.content)
		        .attr('data-time', scheduleData.time)
		        .attr('data-flg', scheduleData.todoFlg)
		        .attr('data-color', scheduleData.color)
		        .attr('draggable', true)
		        .html(scheduleData.title);
		} else if (currentUrl.endsWith('/calendar/weekly')) {
			return $('<div>').addClass('schedule user' + scheduleData.userId + ' ' + scheduleData.type)
		        .attr('data-key', scheduleData.id)
		        .attr('data-id', scheduleData.userId)
		        .attr('data-content', scheduleData.content)
		        .attr('data-time', scheduleData.time)
		        .attr('data-flg', scheduleData.todoFlg)
		        .attr('data-type', scheduleData.type)
		        .attr('draggable', true)
		        .html(scheduleData.title);
		}
	}
	
	function insertScheduleElement($dropCell, scheduleElement) {
//		var scheduleBox = $dropCell.find('.schedule-box');
	    var inserted = false;
	    $dropCell.find('.schedule').each(function() {
	        var existingTime = $(this).data('time');
	        if (!scheduleElement.data('time') || (existingTime != null && scheduleElement.data('time') < existingTime)) {
	            scheduleElement.insertBefore($(this));
	            inserted = true;
	            return false;
	        }
	    });
	
	    if (!inserted) {
	        $dropCell.append(scheduleElement);
	    }
	}
    /*---------------------------------------------------*/
    // アクションボタンのクリックイベント（登録・更新の両方を扱う）
    $(".action-button").on("click", function() {
        var scheduleId = $(this).data("id");
        var updatedAt = $(this).data("date");
        var insertUrl = $(this).data("insert-action");
        var updateUrl = $(this).data("update-action");
        var url = scheduleId ? updateUrl : insertUrl; 

        $("#scheduleId").val(scheduleId || '');
        $("#updatedAt").val(updatedAt);
        $("form").attr("action", url);
        $("form").submit();
    });
    
    $(".return-button").on("click", function() {
		$("form").attr("action", $(this).data("action"));
		$("form").submit();
	});
	
	$(".btn-monthly").on("click", function() {
		$("form").attr("action", $(this).data("action"));
		$("form").submit();
	});
	
	$(".btn-weekly").on("click", function() {
		$("form").attr("action", $(this).data("action"));
		$("form").submit();
	});
    
    $(".delete-button").on("click", function() {
		// ユーザーに確認を求める
	    var confirmDelete = confirm("本当に削除しますか？");
	    
	    if (confirmDelete) {
			const scheduleId = $(this).data("id");
			const updatedAt = $(this).data("date");
			const url = $(this).data("delete-action");
			
			$("#scheduleId").val(scheduleId);
	        $("#updatedAt").val(updatedAt);
	        $("form").attr("action", url);
	        $("form").submit();
		}
		
	});
	
	$("#selectAll").on("click", function() {
		$('.userCheckBox').prop('checked', true);
		const currentUrl = window.location.pathname;
		const userIds = getSelectedUserIds();
		const todoFlg = $('.todo-group input[type="checkbox"]').is(':checked');
		const date = $('#date2').val();
		const url = $("form").attr("action") + "/selectAll";
		const csrfToken = $("*[name=_csrf]").val();
		
		let requestData = {
			userIds: userIds,
			todoFlg: todoFlg,
			date: date,
			_csrf: csrfToken
		}
		if (currentUrl.endsWith('/calendar/monthly')) {
			$.ajax({
				url: url,
				type: 'POST',
				contentType: 'application/json',
		        data: JSON.stringify(requestData),
		        beforeSend: function(xhr) {
		            xhr.setRequestHeader('X-CSRF-TOKEN', csrfToken);
		        },
		        success : function(response) {
			        response.forEach(function(schedule) {
	                    var cellSelector = '.table-cell[data-date="' + schedule.date + '"]';
	                    var scheduleBox = $(cellSelector).find('.schedule-box');
	                    var scheduleDiv = createScheduleElement(schedule);
	                    insertScheduleElement(scheduleBox, scheduleDiv);
	                    updateScheduleVisibility();
	                });
			    }
			});
		} else if (currentUrl.endsWith('/calendar/weekly')) {
			$.ajax({
				url: url,
				type: 'POST',
				contentType: 'application/json',
		        data: JSON.stringify(requestData),
		        beforeSend: function(xhr) {
		            xhr.setRequestHeader('X-CSRF-TOKEN', csrfToken);
		        },
		        success: function(response) {
				    $(".calendar-row:not(:first-child)").remove();
				
				    $.each(response, function(index, userResponse) {
				        var user = userResponse.user;
				        var schedules = userResponse.schedules;
				        var weekDates = userResponse.weekDates;
				
				        var $calendarRow = createCalendarRow(user, weekDates, schedules);
				        
				        $(".calendar").append($calendarRow);
				    });
				
				    var $rows = $(".calendar-row:not(:first-child)").get(); // 1行目を除外
				    $rows.sort(function(a, b) {
				        var idA = parseInt($(a).data('id'));
				        var idB = parseInt($(b).data('id'));
				        return idA - idB;
				    });
				
				    $.each($rows, function(index, row) {
				        $(".calendar").append(row);
				    });
				
				    assignEvenRow();
				    updateScheduleVisibility();
				}
			});
		}
	});
	
	$("#deselectAll").on("click", function(e) {
		e.preventDefault()
		const sessionId = $("#sessionId").val();
		const currentUrl = window.location.pathname;
		if (currentUrl.endsWith('/calendar/monthly')) {
			$('.userCheckBox').prop('checked', false);
			$('.schedule').not('[data-id="' + sessionId + '"]').remove();
		} else if (currentUrl.endsWith('/calendar/weekly')) {
			$('.userCheckBox').prop('checked', false);
			$('.calendar-row').not('[data-id="' + sessionId + '"]').remove();
		}
		updateScheduleVisibility();
	});
	
    /*---------------------------------------------------*/
    // 日付がクリックされたときのイベントハンドラ
    $(".area-sub").on("click", ".day", function() {
        const clickedDate = $(this).data("date");
        $("#date1").val(clickedDate);
        $("#date2").val(clickedDate);
        $("form").submit();
    });
    /*---------------------------------------------------*/
	// 前次月・前次週ボタンのクリックイベントを処理
	$(".adjust-time").on("click", function() {
	    let adjusttime;
	    switch(this.id) {
			case "prevWeekButton":
            	adjusttime = "prevWeek";
	            break;
	        case "nextWeekButton":
	            adjusttime = "nextWeek";
	            break;
	        case "prevMonthButton":
	            adjusttime = "prevMonth";
	            break;
	        case "nextMonthButton":
	            adjusttime = "nextMonth";
	            break;
	        default:
	            adjusttime = ""; 
	            break;
		}
		$("#direction").val(adjusttime);
    	$("form").submit();
	});
    /*---------------------------------------------------*/
    $("#prevMonth, #nextMonth").on("click", function() {
        const direction = this.id === "prevMonth" ? "prevMonth" : "nextMonth";
        const currentDate = $("#date1").val();
        const url = $("form").attr("action") + "/changeCalendar";
		const csrfToken = $("*[name=_csrf]").val();
        
        $.ajax({
	        url: url,
	        type: 'POST',
	        data: {
				direction: direction,
	            date1: currentDate,
	            _csrf: csrfToken 
	        },
	        success: function(response) {
	            updateSubCalendar(response.subCalendar);
	            $("#subMonth").text(response.subMonth);
	            $("#date1").val(response.date1);
	        }
	    });
	});
	// JSONからサブカレンダーを生成する処理
	function updateSubCalendar(data) {
	    $("#calendar-container").find(".subCalendar").remove();
	
	    data.forEach(week => {
	        const $weekRow = $('<tr>').addClass('subCalendar');
	        week.forEach(day => {
	            const $dayCell = $('<td>').addClass(day.isToday ? 'today' : '')
	                                      .addClass(day.isNotThisMonth ? 'not-this-month' : '');
	                                      
	            const $dayDiv = $('<div>').addClass('day')
	                                      .attr('data-date', day.date)
	                                      .text(day.day);
	            $dayCell.append($dayDiv);
	            $weekRow.append($dayCell);
	        });
	        $("#calendar-container").append($weekRow);
	    });
	}
});