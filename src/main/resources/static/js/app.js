/**
 * 
 */
$(function(){
    $("#login").on("click", function() {
        const $form = $(this).parents("form");
        $form.attr("action", $(this).data("action"));
        $form.submit();
    });
    
    $(".menu-hamburger").on("click", function() {
        if ($(this).hasClass("active")) {
            $(this).removeClass("active");
            $(this).find("ul").hide();
        } else {
            $(this).addClass("active");
            $(this).find("ul").show();
        }
    });
    $("button, .header-group .screen-menu .menu-hamburger ul li").on("click", function() {
        $("form").attr("action", $(this).data("src"));
        $("form").submit();
    });
    $('.message-close').click(function() {
        $(this).parent('.message-content').hide();
    });
    $(".modal-close").on("click", function() {
		$("#modal").removeClass("active");
	});
});