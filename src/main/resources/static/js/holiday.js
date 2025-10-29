/**
 * 
 */
$(function(){
    $("input[type='checkbox']").on("click", function() {
		if ($(this).prop("checked")) {
			$(this).parent().addClass("holiday");
		} else {
			$(this).parent().removeClass("holiday");
		}
	});
	$("select").on("change", function() {
		$("form").submit();
	});
    $("button").on("click", function() {
		const $form = $(this).parents("form");
        $form.attr("action", $(this).data("src"));
        $form.submit();
    });
});