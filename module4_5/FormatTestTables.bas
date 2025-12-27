Sub FormatTestTables()
    '
    ' Макрос для автоматического форматирования таблиц тестирования
    ' Создано для VolunteerTrack 1.01
    '
    
    Dim ws As Worksheet
    Dim lastRow As Long
    Dim i As Long
    
    On Error Resume Next
    
    ' Отключаем обновление экрана для ускорения
    Application.ScreenUpdating = False
    Application.Calculation = xlCalculationManual
    
    Set ws = ActiveSheet
    lastRow = ws.Cells(ws.Rows.Count, 1).End(xlUp).Row
    
    ' Устанавливаем ширину столбцов
    ws.Columns("A:A").ColumnWidth = 25
    ws.Columns("B:B").ColumnWidth = 35
    ws.Columns("C:C").ColumnWidth = 25
    ws.Columns("D:D").ColumnWidth = 15
    ws.Columns("E:E").ColumnWidth = 5
    
    ' Обрабатываем каждую строку
    For i = 1 To lastRow
        ' Проверяем, является ли строка заголовком таблицы
        If Not IsEmpty(ws.Cells(i, 1).Value) Then
            If InStr(1, CStr(ws.Cells(i, 1).Value), "Таблица") > 0 Then
                ' Форматируем заголовок таблицы
                With ws.Range(ws.Cells(i, 1), ws.Cells(i, 5))
                    .Merge
                    .Font.Bold = True
                    .Font.Size = 11
                    .HorizontalAlignment = xlLeft
                    .VerticalAlignment = xlCenter
                    .Borders.LineStyle = xlContinuous
                    .Borders.Weight = xlThin
                End With
            
            ' Строка с "Название:"
            ElseIf CStr(ws.Cells(i, 1).Value) = "Название:" Then
                With ws.Cells(i, 1)
                    .Font.Bold = True
                    .Borders.LineStyle = xlContinuous
                    .Borders.Weight = xlThin
                    .HorizontalAlignment = xlLeft
                    .VerticalAlignment = xlCenter
                End With
                With ws.Range(ws.Cells(i, 2), ws.Cells(i, 5))
                    .Merge
                    .Borders.LineStyle = xlContinuous
                    .Borders.Weight = xlThin
                    .HorizontalAlignment = xlLeft
                    .VerticalAlignment = xlCenter
                End With
            
            ' Строка с "Функция:"
            ElseIf CStr(ws.Cells(i, 1).Value) = "Функция:" Then
                With ws.Cells(i, 1)
                    .Font.Bold = True
                    .Borders.LineStyle = xlContinuous
                    .Borders.Weight = xlThin
                    .HorizontalAlignment = xlLeft
                    .VerticalAlignment = xlCenter
                End With
                With ws.Range(ws.Cells(i, 2), ws.Cells(i, 5))
                    .Merge
                    .Borders.LineStyle = xlContinuous
                    .Borders.Weight = xlThin
                    .HorizontalAlignment = xlLeft
                    .VerticalAlignment = xlCenter
                End With
            
            ' Строка заголовков колонок
            ElseIf CStr(ws.Cells(i, 1).Value) = "Действие" Or _
                   (CStr(ws.Cells(i, 1).Value) = "" And CStr(ws.Cells(i, 3).Value) = "Ожидаемый результат") Then
                With ws.Range(ws.Cells(i, 1), ws.Cells(i, 5))
                    .Font.Bold = True
                    .Interior.Color = RGB(220, 220, 220)
                    .HorizontalAlignment = xlCenter
                    .VerticalAlignment = xlCenter
                    .Borders.LineStyle = xlContinuous
                    .Borders.Weight = xlThin
                    .WrapText = True
                End With
            
            ' Строки с маркерами результатов
            ElseIf InStr(1, CStr(ws.Cells(i, 4).Value), "• пройден") > 0 Or _
                   InStr(1, CStr(ws.Cells(i, 4).Value), "• провален") > 0 Or _
                   InStr(1, CStr(ws.Cells(i, 4).Value), "• заблокирован") > 0 Then
                With ws.Range(ws.Cells(i, 1), ws.Cells(i, 3))
                    .Merge
                    .Borders.LineStyle = xlContinuous
                    .Borders.Weight = xlThin
                End With
                With ws.Cells(i, 4)
                    .Borders.LineStyle = xlContinuous
                    .Borders.Weight = xlThin
                    .HorizontalAlignment = xlLeft
                    .VerticalAlignment = xlTop
                End With
            
            ' Строки разделов
            ElseIf CStr(ws.Cells(i, 1).Value) = "Предусловие:" Or _
                   CStr(ws.Cells(i, 1).Value) = "Шаги теста:" Or _
                   CStr(ws.Cells(i, 1).Value) = "Постусловие:" Then
                With ws.Range(ws.Cells(i, 1), ws.Cells(i, 5))
                    .Merge
                    .Font.Bold = True
                    .Interior.Color = RGB(192, 192, 192)
                    .HorizontalAlignment = xlLeft
                    .VerticalAlignment = xlCenter
                    .Borders.LineStyle = xlContinuous
                    .Borders.Weight = xlMedium
                End With
            
            ' Пустые строки
            ElseIf CStr(ws.Cells(i, 1).Value) = "" And CStr(ws.Cells(i, 2).Value) = "" And _
                   CStr(ws.Cells(i, 3).Value) = "" And CStr(ws.Cells(i, 4).Value) = "" Then
                ws.Rows(i).RowHeight = 6
            
            ' Обычные строки с данными
            ElseIf CStr(ws.Cells(i, 1).Value) <> "" Or CStr(ws.Cells(i, 2).Value) <> "" Or _
                   CStr(ws.Cells(i, 3).Value) <> "" Or CStr(ws.Cells(i, 4).Value) <> "" Then
                
                ' Если это строка с результатом "Тест пройден"
                If CStr(ws.Cells(i, 4).Value) = "Тест пройден" Or CStr(ws.Cells(i, 3).Value) = "Тест пройден" Then
                    With ws.Range(ws.Cells(i, 1), ws.Cells(i, 2))
                        .Merge
                        .Borders.LineStyle = xlContinuous
                        .Borders.Weight = xlThin
                        .HorizontalAlignment = xlLeft
                        .VerticalAlignment = xlCenter
                        .WrapText = True
                    End With
                    With ws.Cells(i, 3)
                        .Borders.LineStyle = xlContinuous
                        .Borders.Weight = xlThin
                        .HorizontalAlignment = xlLeft
                        .VerticalAlignment = xlCenter
                        .WrapText = True
                    End With
                    With ws.Cells(i, 4)
                        .Borders.LineStyle = xlContinuous
                        .Borders.Weight = xlThin
                        .HorizontalAlignment = xlCenter
                        .VerticalAlignment = xlCenter
                        .Font.Bold = True
                    End With
                Else
                    ' Обычное форматирование строк
                    With ws.Cells(i, 1)
                        .Borders.LineStyle = xlContinuous
                        .Borders.Weight = xlThin
                        .HorizontalAlignment = xlLeft
                        .VerticalAlignment = xlCenter
                        .WrapText = True
                    End With
                    With ws.Cells(i, 2)
                        .Borders.LineStyle = xlContinuous
                        .Borders.Weight = xlThin
                        .HorizontalAlignment = xlLeft
                        .VerticalAlignment = xlCenter
                        .WrapText = True
                    End With
                    If CStr(ws.Cells(i, 3).Value) <> "" Then
                        With ws.Cells(i, 3)
                            .Borders.LineStyle = xlContinuous
                            .Borders.Weight = xlThin
                            .HorizontalAlignment = xlLeft
                            .VerticalAlignment = xlCenter
                            .WrapText = True
                        End With
                    End If
                    If CStr(ws.Cells(i, 4).Value) <> "" Then
                        With ws.Cells(i, 4)
                            .Borders.LineStyle = xlContinuous
                            .Borders.Weight = xlThin
                            .HorizontalAlignment = xlLeft
                            .VerticalAlignment = xlCenter
                            .WrapText = True
                        End With
                    End If
                End If
            End If
        End If
        
        ' Автоподбор высоты строки
        If CStr(ws.Cells(i, 1).Value) <> "" Or CStr(ws.Cells(i, 2).Value) <> "" Then
            ws.Rows(i).AutoFit
        End If
    Next i
    
    ' Устанавливаем общие параметры
    With ws.Cells
        .Font.Name = "Times New Roman"
        .Font.Size = 10
    End With
    
    ' Включаем обратно обновление экрана
    Application.Calculation = xlCalculationAutomatic
    Application.ScreenUpdating = True
    
    MsgBox "Форматирование таблиц завершено!", vbInformation, "Готово"
    
End Sub
