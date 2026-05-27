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
                chart.on('click', function (params) {
                    window.location.href = `/issues?tool=${tool}&reference=${reference}&property=category&value=${encodeURIComponent(params.name)}`;
                });
                chart.resize();
            });

        $.get(
            "ajax/severity",
            {tool: tool, reference: reference},
            function (severities) {
                const chart = echarts.init($('#severity-chart')[0]);
                const option = {
                    xAxis: {
                        type: 'category',
                        data: severities.labels
                    },
                    yAxis: {
                        type: 'value'
                    },
                    series: [
                        {
                            type: 'bar',
                            data: severities.values
                        }
                    ]
                };

                chart.setOption(option);
                chart.on('click', function (params) {
                    window.location.href = `/issues?tool=${tool}&reference=${reference}&property=severity&value=${encodeURIComponent(params.name)}`;
                });
                chart.resize();
            });

        $.get(
            "ajax/fileName",
            {tool: tool, reference: reference},
            function (fileNames) {
                const shortLabels = fileNames.labels.map(label => label.split(/[\\/]/).pop());

                const chart = echarts.init($('#fileName-chart')[0]);
                const option = {
                    tooltip: {
                        trigger: 'axis',
                        axisPointer: { type: 'shadow' },
                        formatter: function (params) {
                            let fullPath = fileNames.labels[params[0].dataIndex];
                            return `<b>Pfad:</b> ${fullPath}<br/><b>Issues:</b> ${params[0].value}`;
                        }
                    },
                    grid: {
                        top: 20,
                        left: 20,
                        right: 20,
                        bottom: 40,
                        containLabel: true
                    },
                    xAxis: {
                        type: 'category',
                        data: shortLabels,
                        axisLabel: {
                            rotate: 45,
                            interval: 'auto',
                            fontSize: 10,
                            hideOverlap: true
                        }
                    },
                    yAxis: { type: 'value' },
                    dataZoom: [
                        {
                            type: 'slider',
                            show: true,
                            bottom: 10,
                            height: 20,
                            start: 0,
                            end: 35,
                            showDetail: false
                        },
                        { type: 'inside' }
                    ],
                    series: [{
                        name: 'Issues',
                        type: 'bar',
                        data: fileNames.values,
                        itemStyle: { color: '#5470c6' }
                    }]
                };
                chart.setOption(option);
                chart.on('click', function (params) {
                    const fullPath = fileNames.labels[params.dataIndex];
                    window.location.href = `/issues?tool=${tool}&reference=${reference}&property=file&value=${encodeURIComponent(fullPath)}`;
                });
                chart.resize();
            });



        $.get(
            "ajax/type",
            {tool: tool, reference: reference},
            function (types) {
                const chart = echarts.init($('#type-chart')[0]);
                const option = {
                    tooltip: {
                        trigger: 'axis',
                        axisPointer: { type: 'shadow' },
                        formatter: function (params) {
                            let typeName = types.labels[params[0].dataIndex];
                            return `<b>Type:</b> ${typeName}<br/><b>Issues:</b> ${params[0].value}`;
                        }
                    },
                    grid: {
                        top: 20,
                        left: 20,
                        right: 20,
                        bottom: 40,
                        containLabel: true
                    },
                    xAxis: {
                        type: 'category',
                        data: types.labels,
                        axisLabel: {
                            interval: 0,
                            rotate: 45,
                            fontSize: 10
                        }
                    },
                    yAxis: {
                        type: 'value'
                    },
                    dataZoom: [
                        {
                            type: 'slider',
                            show: true,
                            bottom: 10,
                            height: 20,
                            start: 0,
                            end: 50,
                            showDetail: false
                        },
                        {
                            type: 'inside'
                        }
                    ],
                    series: [
                        {
                            type: 'bar',
                            data: types.values,
                            itemStyle: { color: '#5470c6' }
                        }
                    ]
                };

                chart.setOption(option);
                chart.on('click', function (params) {
                    window.location.href = `/issues?tool=${tool}&reference=${reference}&property=type&value=${encodeURIComponent(params.name)}`;
                });
                chart.resize();
            });

    });

