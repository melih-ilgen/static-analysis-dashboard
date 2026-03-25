// When the document is ready, the charts will be created and initialized with the data fetched asynchronously
// from the server.
$(document).ready(
    function () {
        const tool = $('#tool').text();
        const reference = $('#reference').text();

        $.get(
            "ajax/categories", // URL
            {tool: tool, reference: reference}, // Input parameters
            function (categories) { // Callback function to handle the response of the Ajax request
                const chart = echarts.init($('#categories-chart')[0]);
                const option = {
                    xAxis: {
                        type: 'category',
                        data: categories.labels
                    },
                    yAxis: {
                        type: 'value'
                    },
                    series: [
                        {
                            type: 'bar',
                            data: categories.values
                        }
                    ]
                };

                chart.setOption(option);
                chart.resize();
            });

    });

