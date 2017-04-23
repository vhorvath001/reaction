var positions = [];

$( function() {
    // showing tooltip to help how to specify the date format at log header
    $(function() {
        $( '#icon_question_dateformat' ).tooltip({
            position: {
                my: "left-325 bottom",
                at: "right top"
            },
            content: $('#t_dateFormat').html(),
            open: function (event, ui) {
                ui.tooltip.css("max-width", "900px");
            }
        });
    });

    // ---------------------- jQuery for configuring the log header pattern dialog ----------------------
    $("#log_header_pattern_dialog").dialog({
        autoOpen: false,
        height: 560,
        width: 900,
        modal: true,
        buttons: {
            "Ok": function() {
                if ( $("#i_log_header").text().length > 0) {
                    $("#id_log_header_pattern").val( $("#i_log_header").text() );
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

    // ---------------------- checking the maintenance window fields before submit the form ----------------------
    $("#f_system_update").submit(function() {
        return check_maintenance_window("monday") && check_maintenance_window("tuesday") && check_maintenance_window("wednesday")
            && check_maintenance_window("thursday") && check_maintenance_window("friday") && check_maintenance_window("saturday")
            && check_maintenance_window("sunday");
    });

    function check_maintenance_window(day) {
        var regexpr = /^([0-2][0-9]:[0-5][0-9]-[0-2][0-9]:[0-5][0-9])(, [ ]*[0-2][0-9]:[0-5][0-9]-[0-2][0-9]:[0-5][0-9])*$/g;
        if ($("#i_maint_w_"+day).val()) {
            var n = $("#i_maint_w_"+day).val().search(regexpr);
            if (n != 0) {
                $("#l_maint_w_"+day+"_error").html("Warning! The time range is invalid!");
                return false;
            } else {
                $("#l_maint_w_"+day+"_error").html("");
            }
        }
        return true;
    }

    // ---------------------- jQuery for building the log header accordion ----------------------
    var accordion_log_header_pattern = $("#accordion_log_header_pattern").accordion({
        heightStyle: "content",
        active: 0,
        event: false
    });
    $( "#accordion-resizer" ).resizable({
        minHeight: 400,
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
            $("#i_log_header").text( ta.value.substr(p.start, p.end - p.start) );
            accordion_log_header_pattern.accordion('option', 'active', 1);
        }
    });

    $("#b_to_first_accord").on("click", function(e) {
        $("#i_log_header").val("");
        positions = [];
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
        var doc = target.ownerDocument || target.document;
        var win = doc.defaultView || doc.parentWindow;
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
        else if (typeof win.getSelection != "undefined") {
            var sel;
            sel = win.getSelection();
            if (sel.rangeCount > 0) {
                var range = win.getSelection().getRangeAt(0);
                var preCaretRange = range.cloneRange();
                preCaretRange.selectNodeContents(target);
                preCaretRange.setEnd(range.startContainer, range.startOffset);
                p.start = preCaretRange.toString().length;
                preCaretRange.setEnd(range.endContainer, range.endOffset);
                p.end = preCaretRange.toString().length;
            }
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
        // disable the button after clicking execpt the UNKNOWN
        if (targetId != 'b_p_unknown') {
            $("#"+targetId).attr("disabled", true);
        }
        if (p.end > p.start) {
            var log_header = $("#i_log_header").text();
            $("#i_log_header").html( getLogHeaderPatternType(log_header, p.start, p.end, targetId) );
        }
    });

    function getLogHeaderPatternType(log_header_text, start, end, targetId) {
        if (targetId != 'b_p_date') {
            //return log_header_text.substr(0, start) + '<kbd>' + '[~' + targetId.substr(4).toUpperCase() + ']' + '</kbd>' + log_header_text.substr(end);
            return buildHtml(start, end, log_header_text, targetId);
        } else {
            if ( !$("#i_date_pattern").val() ) {
                alert("The date format textbox cannot be empty!");
                $("#"+targetId).attr("disabled", false);
                return log_header_text;
            } else {
                // DATE:dd-MMM-yyyy HH:mm:ss
                return buildHtml(start, end, log_header_text, targetId);
            }
        }
    }

    function buildHtml(start, end, log_header_text, targetId) {
        var date_pattern = $("#i_date_pattern").val();
        if (targetId != 'b_p_date') {
            var new_log_header_text = log_header_text.substr(0, start) + '[~' + targetId.substr(4).toUpperCase() + ']' + log_header_text.substr(end);
        } else {
            var new_log_header_text = log_header_text.substr(0, start) + '[~' + targetId.substr(4).toUpperCase() + ':' + date_pattern + ']' + log_header_text.substr(end);
        }
        new_log_header_text = new_log_header_text.replace(/\[~UNKNOWN\]/g, '<kbd>[~UNKNOWN]</kbd>')
                                                 .replace(/\[~LOGLEVEL\]/g, '<kbd>[~LOGLEVEL]</kbd>')
                                                 .replace(/\[~DATE:[^\]]*\]/i, '<kbd>' + '[~DATE:' + date_pattern + ']' + '</kbd>');
        return new_log_header_text;
    }
 });
