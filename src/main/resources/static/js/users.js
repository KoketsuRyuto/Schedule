/**
 * 
 */
$(function(){
    /*---------------------------------------------------*/
    // アクションボタンのクリックイベント（登録・更新の両方を扱う）
    $(".action-button").on("click", function() {
        var userId = $(this).data("id");
        var updatedAt = $(this).data("date");
        var insertUrl = $(this).data("insert-action");
        var updateUrl = $(this).data("update-action");
        var url = userId ? updateUrl : insertUrl; 

        $("#userId").val(userId || '');
        $("#updatedAt").val(updatedAt);
        $("form").attr("action", url);
        $("form").submit();
    });
    /*---------------------------------------------------*/
    // 編集ボタンのクリックイベント
    $(".edit-button").on("click", function() {
		var userId = $(this).data("id");
		var updatedAt = $(this).data("date");
		var url = $(this).data("action");
		$("#userId").val(userId);
		$("#updatedAt").val(updatedAt);
		$("form").attr("action", url);
		$("form").submit();
	});
	/*---------------------------------------------------*/
    // 戻るボタンのクリックイベント
    $(".back").on("click", function() {
		var url = $(this).data("action");
		$("form").attr("action", url);
		$("form").submit();
	});
	/*---------------------------------------------------*/
	// 新規ボタンのクリックイベント
	$(".new-button").on("click", function(){
		var userId = $(this).data("id");
		var url = $(this).data("action");
		$("#userId").val(userId);
		$("form").attr("action", url);
		$("form").submit();
	});
	/*---------------------------------------------------*/
	// 削除ボタンのクリックイベント
	$(".delete-button").on("click", function() {
	    // ユーザーに確認を求める
	    var confirmDelete = confirm("本当に削除しますか？");

	    if (confirmDelete) {
	        var userId = $(this).data("id");
	        var updatedAt = $(this).data("date");
	        var url = $(this).data("action");
	
	        $("#userId").val(userId);
	        $("#updatedAt").val(updatedAt);
	        $("form").attr("action", url);
	        $("form").submit();
	    }
	});
	/*---------------------------------------------------*/
});