$( function() {
    // showing tooltip to help how to specify the date format at log header
    $(function() {
        $( '#icon_question_dateformat' ).tooltip({
            content: $('#t_dateFormat').html(),
            open: function (event, ui) {
                ui.tooltip.css("max-width", "800px");
            }
        });
    });

    // ---------------------- jQuery for configuring the log header pattern dialog ----------------------
    $("#log_header_pattern_dialog").dialog({
        autoOpen: false,
        height: 700,
        width: 900,
        modal: true,
        buttons: {
            "Ok": function() {
                if ( $("#i_log_header").val()) {
                    $("#id_log_header_pattern").val( $("#i_log_header").val() );
                    $("#log_header_pattern_dialog").dialog("close");
                } else {
                    alert("The log header pattern input field cannot be empty!");
                }
            },
            Cancel: function() {
                $("#log_header_pattern_dialog").dialog("close");
            }
        }
    });

    // ---------------------- jQuery for building the log header accordion ----------------------
    var accordion_log_header_pattern = $("#accordion_log_header_pattern").accordion({
        heightStyle: "fill",
        active: 0,
        event: false
    });
    $( "#accordion-resizer" ).resizable({
        minHeight: 480,
        minWidth: 830,
        resize: function() {
            $( "#accordion_log_header_pattern" ).accordion( "refresh" );
        }
    });

    // ---------------------- jQuery for handling the Next and Reset buttons events ----------------------
    $("#b_to_sec_accord").on("click", function(e) {
        var ta = document.getElementById("ta_log");
        var p = getPositions(ta);
        if (p.end > p.start && ta.value.substr(p.start, p.end - p.start).indexOf("\n") != -1) {
            alert("The selected text mustn't contain line break!");
        } else {
            $("#i_log_header").val( ta.value.substr(p.start, p.end - p.start) );
            accordion_log_header_pattern.accordion('option', 'active', 1);
        }
    });

    $("#b_to_first_accord").on("click", function(e) {
        $("#i_log_header").val("");
        $("#b_p_date, #b_p_loglevel, #b_p_component, #b_p_errorcode, #b_p_class, #b_p_unknown").attr("disabled", false);
        accordion_log_header_pattern.accordion('option', 'active', 0);
    });

    // ---------------------- jQuery for handling the textarea events ----------------------
    $("#ta_log").click(function(e) {
        var ta = document.getElementById("ta_log");
        var endPos = getPositions(ta).end;
        var startPos = getStartPosition(ta, endPos);
        selectTextInTa(ta, startPos, endPos);
    });

    // get the start and the end positions of the selected text in input field / textarea
    function getPositions(target) {
        var p = {start: 0, end:0};
        p.end = 0;
        // IE support
        if (document.selection) {
            target.focus();
            var bookmark = document.selection.createRange().getBookmark();
            var sel = target.createTextRange();
            var bfr = sel.duplicate();
            sel.moveToBookmark(bookmark);
            bfr.setEndPoint("EndToStart", sel);
            p.start = bfr.text.length;
            p.end = s.start + sel.text.length;
        }
        // Firefox (and other) support
        else if (typeof target.selectionStart == "number" && typeof target.selectionEnd == "number") {
            p.start = target.selectionStart;
            p.end = target.selectionEnd;
        }
        return p;
    }

    function getStartPosition(ta, endPos) {
        var wholeTillEnd = ta.value.substr(0, endPos);
        var lastIndex = wholeTillEnd.lastIndexOf('\n');
        return lastIndex == -1 ? 0 : lastIndex+1;
    }

    function selectTextInTa(ta, startPos, endPos) {
        ta.focus();
        if (typeof ta.selectionStart != "undefined") {
            ta.selectionStart = startPos;
            ta.selectionEnd = endPos;
        } else if (document.selection && document.selection.createRange) {
            // IE branch
            ta.select();
            var range = document.selection.createRange();
            range.collapse(true);
            range.moveEnd("character", endPos);
            range.moveStart("character", startPos);
            range.select();
        }
    }

    // ---------------------- jQuery for opening the log header dialog ----------------------
    $("#button_open_log_header_pattern").click(function(e) {
        // opening the dialog
        $("#log_header_pattern_dialog").dialog("open");
    });

    // ---------------------- jQuery for handling the buttons on the 2nd accordion ----------------------
    $("#b_p_date, #b_p_loglevel, #b_p_component, #b_p_errorcode, #b_p_class, #b_p_unknown").click(function(e) {
        // modifying the log header pattern input field on the 2nd tab by replacing the value with the pattern (eg. [~LOGLEVEL])
        var targetId = e.target.id;
        var i = document.getElementById("i_log_header");
        var p = getPositions( i );
        if (p.end > p.start) {
            var log_header = $("#i_log_header").val();
            $("#i_log_header").val( getLogHeaderPatternType(log_header, p.start, p.end, targetId) );
        }
        // disable the button after clicking execpt the UNKNOWN
        if (targetId != 'b_p_unknown') {
            $("#"+targetId).attr("disabled", true);
        }
    });

    function getLogHeaderPatternType(log_header_text, start, end, targetId) {
        if (targetId != 'b_p_date') {
            return log_header_text.substr(0, start) + '[~' + targetId.substr(4).toUpperCase() + ']' + log_header_text.substr(end);
        } else {
            if ( !$("#i_date_pattern").val() ) {
                alert("The date format textbox cannot be empty!");
                return log_header_text;
            } else {
                // DATE:dd-MMM-yyyy HH:mm:ss
                return log_header_text.substr(0, start) + '[~DATE:' + $("#i_date_pattern").val() + ']' + log_header_text.substr(end);
            }
        }
    }
 });
