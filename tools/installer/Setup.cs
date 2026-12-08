/* XHSI XP12 Community Edition - role-based setup, 2026-12-07.
 * SPDX-License-Identifier: GPL-2.0-or-later
 * Boricua66 project; replaces the Beta 2.1 setup front end.
 */
using System;
using System.Collections.Generic;
using System.Diagnostics;
using System.Drawing;
using System.IO;
using System.Net;
using System.Net.NetworkInformation;
using System.Net.Sockets;
using System.Reflection;
using System.Runtime.InteropServices;
using System.Security.Cryptography;
using System.Threading;
using System.Windows.Forms;
[assembly: AssemblyTitle("XHSI XP12 Community Edition Setup")]
[assembly: AssemblyProduct("XHSI XP12 Community Edition")]
[assembly: AssemblyVersion("1.0.3.4")]
[assembly: AssemblyFileVersion("1.0.3.4")]
namespace XhsiCommunitySetup {
    internal sealed class Options {
        public string Mode, Simulator, App, Nav, Globe, Java, Log, WeatherMode;
        public bool Upgrade, Shortcut;
        public string Failure, ActualWeatherMode;
    }
    internal static class Engine {
        internal const string Jar = "XHSI-XP12-Community.jar";
        internal static string Package { get { return AppDomain.CurrentDomain.BaseDirectory; } }
        internal static string Quote(string s) {
            if (s.IndexOf('"') >= 0) throw new ArgumentException("Invalid quote in path.");
            int n = 0; for (int i=s.Length-1; i>=0 && s[i]=='\\'; i--) n++;
            return "\"" + s + new string('\\',n) + "\"";
        }
        internal static string Hash(string path) {
            using (SHA256 sha = SHA256.Create()) using (FileStream file = File.OpenRead(path))
                return BitConverter.ToString(sha.ComputeHash(file)).Replace("-", "");
        }
        internal static string Addresses() {
            List<string> result = new List<string>();
            foreach (NetworkInterface nic in NetworkInterface.GetAllNetworkInterfaces()) {
                if (nic.OperationalStatus != OperationalStatus.Up || nic.NetworkInterfaceType == NetworkInterfaceType.Loopback) continue;
                foreach (UnicastIPAddressInformation a in nic.GetIPProperties().UnicastAddresses) {
                    if (a.Address.AddressFamily == AddressFamily.InterNetwork && !IPAddress.IsLoopback(a.Address))
                        result.Add(nic.Name + ": " + a.Address);
                }
            }
            return result.Count == 0 ? "No active IPv4 address detected." : String.Join(Environment.NewLine, result.ToArray());
        }
        internal static int Run(Options o) {
            Directory.CreateDirectory(Path.GetDirectoryName(o.Log));
            using (StreamWriter log = new StreamWriter(o.Log, false)) {
                log.AutoFlush = true;
                log.WriteLine("XHSI XP12 Community Edition v1.0 Beta 3 RC3 UI1: " + o.Mode);
                try {
                    string script = Path.Combine(Package, @"Installer\Install-XHSI.ps1");
                    string args = "-NoProfile -NonInteractive -ExecutionPolicy Bypass -File " + Quote(script)
                        + " -PackageRoot " + Quote(Package) + " -Mode " + o.Mode;
                    if (o.Mode != "Remote") args += " -XPlaneDir " + Quote(o.Simulator) + " -WeatherMode " + o.WeatherMode;
                    if (o.Mode != "Host") {
                        args += " -InstallDir " + Quote(o.App) + " -JavaExe " + Quote(o.Java);
                        if (!String.IsNullOrWhiteSpace(o.Nav)) args += " -NavigationDir " + Quote(o.Nav);
                        if (!String.IsNullOrWhiteSpace(o.Globe)) args += " -GlobeDir " + Quote(o.Globe);
                    }
                    if (o.Mode != "Remote" && o.Upgrade) args += " -AllowPluginUpgrade";
                    ProcessStartInfo psi = new ProcessStartInfo(Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.System), @"WindowsPowerShell\v1.0\powershell.exe"), args);
                    psi.WorkingDirectory = Package; psi.UseShellExecute = false; psi.CreateNoWindow = true;
                    psi.RedirectStandardOutput = true; psi.RedirectStandardError = true;
                    object gate = new object();
                    using (Process p = new Process()) {
                        p.StartInfo = psi;
                        p.OutputDataReceived += delegate(object s, DataReceivedEventArgs e) { if (e.Data != null) lock(gate) log.WriteLine(e.Data); };
                        p.ErrorDataReceived += delegate(object s, DataReceivedEventArgs e) {
                            if (e.Data != null) lock(gate) {
                                log.WriteLine("STDERR: " + e.Data);
                                string line=e.Data.Trim();
                                if (line.Length>0 && (String.IsNullOrEmpty(o.Failure) || line.StartsWith("Installation failed:",StringComparison.OrdinalIgnoreCase)))
                                    o.Failure=line;
                            }
                        };
                        p.Start(); p.BeginOutputReadLine(); p.BeginErrorReadLine(); p.WaitForExit();
                        if (p.ExitCode != 0) { if (String.IsNullOrEmpty(o.Failure)) o.Failure="Installer exited with code " + p.ExitCode + ". See the setup log."; return p.ExitCode; }
                    }
                    if (o.Mode != "Host") {
                        if (Hash(Path.Combine(o.App, Jar)) != Hash(Path.Combine(Package, "Application", Jar))) throw new IOException("Installed application hash mismatch.");
                        if (File.ReadAllText(Path.Combine(o.App,"connection-mode.txt")).Trim() != o.Mode) throw new IOException("Installed connection mode mismatch.");
                        foreach (string f in new string[] { "XHSI.properties", "java-path.txt", "Launch-XHSI.cmd", "Launch-XHSI-Passive.cmd" })
                            if (!File.Exists(Path.Combine(o.App,f))) throw new IOException("Missing installed file: " + f);
                    }
                    if (o.Mode != "Remote") {
                        string relative = @"Resources\plugins\XHSI2_plugin\64\win.xpl";
                        if (Hash(Path.Combine(o.Simulator,relative)) != Hash(Path.Combine(Package,@"Plugin\XHSI2_plugin\64\win.xpl"))) throw new IOException("Installed plugin hash mismatch.");
                        string weather = @"xhsi-weather\64\win.xpl";
                        if (Hash(Path.Combine(o.Simulator,@"Resources\plugins",weather)) != Hash(Path.Combine(Package,"Plugin",weather))) throw new IOException("Installed weather plugin hash mismatch.");
                        string actualMode = File.ReadAllText(Path.Combine(o.Simulator,@"Resources\plugins\xhsi-weather\mode.txt")).Trim();
                        if (actualMode != "Automatic" && actualMode != "Manual" && actualMode != "Disabled") throw new IOException("Invalid installed weather mode.");
                        if (o.WeatherMode != "Preserve" && o.WeatherMode != actualMode) throw new IOException("Installed weather mode mismatch.");
                        o.ActualWeatherMode=actualMode;
                        log.WriteLine("Weather acquisition mode: " + actualMode);
                    }
                    log.WriteLine("PASS: Selected installation role verified."); return 0;
                } catch (Exception ex) { o.Failure=ex.Message; log.WriteLine("ERROR: " + ex.Message); return 1; }
            }
        }
        internal static string[] Replacements(string simulator) {
            List<string> different=new List<string>();
            string[] rel={@"XHSI2_plugin\64\win.xpl",@"xhsi-weather\64\win.xpl"};
            string[] names={"XHSI telemetry plugin","XHSI weather plugin"};
            for(int i=0;i<rel.Length;i++) {
                string installed=Path.Combine(simulator,@"Resources\plugins",rel[i]);
                string payload=Path.Combine(Package,"Plugin",rel[i]);
                if(!File.Exists(payload)) throw new IOException("Missing package component: " + names[i]);
                if(File.Exists(installed) && Hash(installed)!=Hash(payload)) different.Add(names[i]);
            }
            return different.ToArray();
        }
        internal static string Shortcut(Options o) {
            object shell = null, link = null;
            try {
                string desktop = Environment.GetFolderPath(Environment.SpecialFolder.DesktopDirectory);
                string path = Path.Combine(desktop,"XHSI XP12 Community.lnk");
                if (File.Exists(path)) return "Existing shortcut retained. IMPORTANT: use Launch-XHSI.cmd in the new installed folder, not the old shortcut; old local launchers may compete for radar.";
                Type t = Type.GetTypeFromProgID("WScript.Shell");
                if (t == null) return "Shortcut unavailable. Launch from the installed folder.";
                shell = Activator.CreateInstance(t);
                link = t.InvokeMember("CreateShortcut", BindingFlags.InvokeMethod,null,shell,new object[]{path});
                Type l = link.GetType();
                string javaw = Path.Combine(Path.GetDirectoryName(o.Java),"javaw.exe");
                string target = File.Exists(javaw) ? javaw : Path.Combine(o.App,"Launch-XHSI.cmd");
                l.InvokeMember("TargetPath",BindingFlags.SetProperty,null,link,new object[]{target});
                if (File.Exists(javaw)) l.InvokeMember("Arguments",BindingFlags.SetProperty,null,link,new object[]{"-Dxhsi.weather.direct=false -jar " + Quote(Path.Combine(o.App,Jar))});
                l.InvokeMember("WorkingDirectory",BindingFlags.SetProperty,null,link,new object[]{o.App});
                l.InvokeMember("Description",BindingFlags.SetProperty,null,link,new object[]{"Launch XHSI XP12 Community Edition"});
                l.InvokeMember("Save",BindingFlags.InvokeMethod,null,link,null);
                return "Desktop shortcut created.";
            } catch(Exception ex) { return "Installation succeeded; shortcut unavailable: " + ex.Message; }
            finally { if(link!=null && Marshal.IsComObject(link)) Marshal.ReleaseComObject(link); if(shell!=null && Marshal.IsComObject(shell)) Marshal.ReleaseComObject(shell); }
        }
    }
    internal static class Detect {
        internal const string JavaInstallerUrl = "https://api.adoptium.net/v3/installer/latest/8/ga/windows/x64/jre/hotspot/normal/eclipse?project=jdk";
        internal const string JavaDownloadPage = "https://adoptium.net/temurin/releases/?version=8&os=windows&arch=x64&package=jre";
        internal static string Simulator() {
            List<string> paths = new List<string>();
            try {
                string list = Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.LocalApplicationData), "x-plane_install_12.txt");
                if (File.Exists(list)) paths.AddRange(File.ReadAllLines(list));
            } catch { }
            string systemDrive = Environment.GetEnvironmentVariable("SystemDrive") ?? "C:";
            paths.Add(systemDrive + @"\X-Plane 12");
            paths.Add(Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.DesktopDirectory), "X-Plane 12"));
            paths.Add(Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.ProgramFilesX86), @"Steam\steamapps\common\X-Plane 12"));
            foreach (string raw in paths) {
                try {
                    string path = raw.Trim().Trim('"');
                    if (Path.IsPathRooted(path) && File.Exists(Path.Combine(path, "X-Plane.exe"))) return Path.GetFullPath(path);
                } catch { }
            }
            return "";
        }
        internal static string NewApp(string parent) {
            string path = Path.Combine(parent, "XHSI XP12 Community");
            if (!Directory.Exists(path) && !File.Exists(path)) return path;
            for (int i = 2; i < 1000; ++i) {
                string next = path + " (" + i + ")";
                if (!Directory.Exists(next) && !File.Exists(next)) return next;
            }
            return "";
        }
        private static void AddJava(List<string> list, string home) {
            if (String.IsNullOrWhiteSpace(home)) return;
            try {
                list.Add(Path.Combine(home, "bin", "java.exe"));
                list.Add(Path.Combine(home, "jre", "bin", "java.exe"));
            } catch { }
        }
        internal static bool IsJava8X64(string file) {
            try {
                if (!File.Exists(file) || !String.Equals(Path.GetFileName(file), "java.exe", StringComparison.OrdinalIgnoreCase)) return false;
                ProcessStartInfo psi = new ProcessStartInfo(file, "-XshowSettings:properties -version");
                psi.UseShellExecute = false; psi.CreateNoWindow = true;
                psi.RedirectStandardOutput = true; psi.RedirectStandardError = true;
                using (Process p = Process.Start(psi)) {
                    var stdout = p.StandardOutput.ReadToEndAsync();
                    var stderr = p.StandardError.ReadToEndAsync();
                    if (!p.WaitForExit(5000)) { try { p.Kill(); } catch { } return false; }
                    if (!System.Threading.Tasks.Task.WaitAll(new System.Threading.Tasks.Task[] { stdout, stderr }, 1000)) return false;
                    string version = stdout.Result + stderr.Result;
                    return p.ExitCode == 0 &&
                        System.Text.RegularExpressions.Regex.IsMatch(version, @"(?m)^\s*java\.specification\.version\s*=\s*1\.8\s*$") &&
                        System.Text.RegularExpressions.Regex.IsMatch(version, @"(?m)^\s*sun\.arch\.data\.model\s*=\s*64\s*$");
                }
            } catch { return false; }
        }
        internal static string Java() {
            List<string> paths = new List<string>();
            AddJava(paths, Environment.GetEnvironmentVariable("JAVA_HOME"));
            // Re-read current user and machine values after an external MSI installation.
            foreach (EnvironmentVariableTarget target in new EnvironmentVariableTarget[] { EnvironmentVariableTarget.Machine, EnvironmentVariableTarget.User }) {
                try { AddJava(paths, Environment.GetEnvironmentVariable("JAVA_HOME", target)); } catch { }
            }
            string programs = Environment.GetFolderPath(Environment.SpecialFolder.ProgramFiles);
            foreach (string vendor in new string[] { "Java", "Eclipse Adoptium", "AdoptOpenJDK", "Amazon Corretto", "Azul Systems", "BellSoft" }) {
                try {
                    string dir = Path.Combine(programs, vendor);
                    if (Directory.Exists(dir)) foreach (string child in Directory.GetDirectories(dir)) AddJava(paths, child);
                } catch { }
            }
            foreach (EnvironmentVariableTarget target in new EnvironmentVariableTarget[] { EnvironmentVariableTarget.Machine, EnvironmentVariableTarget.User, EnvironmentVariableTarget.Process }) {
                string currentPath = "";
                try { currentPath = Environment.GetEnvironmentVariable("PATH", target) ?? ""; } catch { }
                foreach (string part in currentPath.Split(';')) {
                    try { if (!String.IsNullOrWhiteSpace(part)) paths.Add(Path.Combine(Environment.ExpandEnvironmentVariables(part.Trim().Trim('"')), "java.exe")); } catch { }
                }
            }
            HashSet<string> seen = new HashSet<string>(StringComparer.OrdinalIgnoreCase);
            int checkedCount = 0;
            foreach (string path in paths) {
                if (!seen.Add(path) || !File.Exists(path)) continue;
                if (++checkedCount > 20) break;
                if (IsJava8X64(path)) return Path.GetFullPath(path);
            }
            return "";
        }
    }
    internal sealed class SetupForm : Form {
        private readonly ComboBox mode=new ComboBox(), weather=new ComboBox();
        private readonly TextBox simulator=new TextBox(), app=new TextBox(), nav=new TextBox(), globe=new TextBox(), java=new TextBox();
        private readonly Button install=new Button(), finish=new Button(), viewLog=new Button(), open=new Button(), detectJava=new Button();
        private readonly CheckBox upgrade=new CheckBox(), shortcut=new CheckBox();
        private readonly Label help=new Label(), status=new Label(), javaStatus=new Label();
        private readonly Label weatherTitle=new Label(), weatherNote=new Label(), dataNote=new Label();
        private readonly FlowLayoutPanel javaLinks=new FlowLayoutPanel();
        private readonly LinkLabel globeLink, runtimeLink;
        private readonly TableLayoutPanel fields=new TableLayoutPanel(), options=new TableLayoutPanel();
        private readonly Panel scroll=new Panel(), completion=new Panel();
        private readonly Dictionary<TextBox,Button> browse=new Dictionary<TextBox,Button>();
        private readonly Dictionary<TextBox,Label> fieldLabels=new Dictionary<TextBox,Label>();
        private bool busy, completed, triedJava, triedSimulator, detectingJava;
        private string lastLog, installedFolder;
        public SetupForm() {
            Text="XHSI XP12 Community Edition v1.0 Beta 3 RC3 UI1 - Setup";
            StartPosition=FormStartPosition.CenterScreen; AutoScaleMode=AutoScaleMode.Dpi;
            Font=new Font("Segoe UI",10F); ClientSize=new Size(880,720); MinimumSize=new Size(690,470); BackColor=Color.White;
            TableLayoutPanel layout=new TableLayoutPanel { Dock=DockStyle.Fill, ColumnCount=1, RowCount=5, Margin=new Padding(0), Padding=new Padding(0) };
            layout.ColumnStyles.Add(new ColumnStyle(SizeType.Percent,100));
            layout.RowStyles.Add(new RowStyle(SizeType.Absolute,78));
            layout.RowStyles.Add(new RowStyle(SizeType.Percent,100));
            layout.RowStyles.Add(new RowStyle(SizeType.AutoSize));
            layout.RowStyles.Add(new RowStyle(SizeType.AutoSize));
            layout.RowStyles.Add(new RowStyle(SizeType.AutoSize));
            Controls.Add(layout);
            Panel header=new Panel { Dock=DockStyle.Fill, BackColor=Color.FromArgb(21,43,66), Margin=new Padding(0) };
            header.Controls.Add(new Label { Text="XHSI XP12 Community Edition", Font=new Font("Segoe UI",19F,FontStyle.Bold), ForeColor=Color.White, AutoSize=true, Location=new Point(18,8) });
            header.Controls.Add(new Label { Text="Version 1.0 Beta 3 RC3  |  Setup UI1", ForeColor=Color.FromArgb(196,215,232), AutoSize=true, Location=new Point(21,48) });
            layout.Controls.Add(header,0,0);
            Panel body=new Panel { Dock=DockStyle.Fill, Margin=new Padding(0) }; layout.Controls.Add(body,0,1);
            scroll.Dock=DockStyle.Fill; scroll.AutoScroll=true; scroll.Padding=new Padding(18,12,18,12); body.Controls.Add(scroll);
            completion.Dock=DockStyle.Fill; completion.Padding=new Padding(20,16,20,16); completion.AutoScroll=true; completion.Visible=false; body.Controls.Add(completion);
            fields.Dock=DockStyle.Top; fields.AutoSize=true; fields.AutoSizeMode=AutoSizeMode.GrowAndShrink; fields.ColumnCount=3;
            fields.ColumnStyles.Add(new ColumnStyle(SizeType.Absolute,160)); fields.ColumnStyles.Add(new ColumnStyle(SizeType.Percent,100)); fields.ColumnStyles.Add(new ColumnStyle(SizeType.Absolute,100)); scroll.Controls.Add(fields);
            Wide(Note("Choose an installation type. Close XHSI; close X-Plane before installing plugins."));
            mode.DropDownStyle=ComboBoxStyle.DropDownList; mode.Dock=DockStyle.Fill;
            mode.Items.AddRange(new object[]{"Local simulator (application + plugins)","Remote workstation (application only)","Simulator host (plugins only)"});
            Wide(mode); Style(help); Wide(help);
            Style(weatherTitle); weatherTitle.Text="Host weather acquisition"; Wide(weatherTitle);
            weather.DropDownStyle=ComboBoxStyle.DropDownList; weather.Dock=DockStyle.Fill;
            weather.Items.AddRange(new object[]{"Keep existing / Automatic for new install","Automatic - request after flight loads","Manual - request using XHSI Weather menu","Disabled - do not request radar"});
            weather.SelectedIndex=0; Wide(weather);
            Style(weatherNote); weatherNote.Text="Only one program should request X-Plane RADR. XHSI displays receive weather passively. Use Manual or Disabled to avoid competing with other weather products."; Wide(weatherNote);
            Field("X-Plane 12 folder",simulator,false,false); Field("XHSI application",app,false,true); Field("Java 8 x64 (JRE)",java,true,false);
            Style(javaStatus); javaStatus.Text="Select an application installation type to check Java."; Wide(javaStatus);
            javaLinks.AutoSize=true; javaLinks.Dock=DockStyle.Fill; javaLinks.WrapContents=true;
            javaLinks.Controls.Add(Link("Download Java 8 x64 JRE (.msi)",Detect.JavaInstallerUrl));
            javaLinks.Controls.Add(Link("Other Java downloads",Detect.JavaDownloadPage));
            detectJava.Text="Detect Again"; detectJava.AutoSize=true; detectJava.Click+=delegate{BeginJavaDetection();};
            javaLinks.Controls.Add(detectJava); Wide(javaLinks);
            Field("Navigation data",nav,false,false); Field("GLOBE terrain data",globe,false,false);
            Style(dataNote); Wide(dataNote);
            globeLink=Link("Get GLOBE terrain data","https://www.ngdc.noaa.gov/mgg/topo/globe.html"); Wide(globeLink);
            runtimeLink=Link("Microsoft VC++ runtime (x64)","https://aka.ms/vc14/vc_redist.x64.exe"); Wide(runtimeLink);
            // Authorization and shortcut controls never belong to the scrolling form.
            options.Dock=DockStyle.Fill; options.AutoSize=true; options.AutoSizeMode=AutoSizeMode.GrowAndShrink; options.ColumnCount=1; options.RowCount=2;
            options.RowStyles.Add(new RowStyle(SizeType.AutoSize)); options.RowStyles.Add(new RowStyle(SizeType.AutoSize));
            options.ColumnStyles.Add(new ColumnStyle(SizeType.Percent,100)); options.Padding=new Padding(16,6,16,4); options.Margin=new Padding(0); options.BackColor=Color.FromArgb(242,245,248);
            upgrade.Text="Allow replacement of different native plugins (backups retained)"; upgrade.AutoSize=true;
            shortcut.Text="Create a desktop shortcut (optional)"; shortcut.Checked=false; shortcut.AutoSize=true;
            options.Controls.Add(upgrade,0,0); options.Controls.Add(shortcut,0,1); layout.Controls.Add(options,0,2);
            status.Dock=DockStyle.Fill; status.AutoSize=true; status.Padding=new Padding(16,5,16,5); status.Margin=new Padding(0); status.ForeColor=Color.FromArgb(75,85,99); status.Text="Choose an installation type."; layout.Controls.Add(status,0,3);
            FlowLayoutPanel footer=new FlowLayoutPanel { Dock=DockStyle.Fill, AutoSize=true, AutoSizeMode=AutoSizeMode.GrowAndShrink, FlowDirection=FlowDirection.RightToLeft, Padding=new Padding(10,6,10,8), WrapContents=true, BackColor=Color.FromArgb(242,245,248), Margin=new Padding(0) };
            finish.Text="Cancel"; finish.AutoSize=true; finish.Click+=delegate{Close();};
            install.Text="Install XHSI"; install.AutoSize=true; install.BackColor=Color.FromArgb(28,95,155); install.ForeColor=Color.White; install.FlatStyle=FlatStyle.Flat; install.Click+=Install;
            viewLog.Text="View setup log"; viewLog.AutoSize=true; viewLog.Enabled=false; viewLog.Click+=delegate{OpenPath(lastLog);};
            open.Text="Open installed folder"; open.AutoSize=true; open.Enabled=false; open.Click+=delegate{OpenPath(installedFolder);};
            footer.Controls.Add(finish); footer.Controls.Add(install); footer.Controls.Add(viewLog); footer.Controls.Add(open); layout.Controls.Add(footer,0,4);
            AcceptButton=install; CancelButton=finish;
            app.Text=Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.LocalApplicationData),@"Programs\XHSI XP12 Community");
            mode.SelectedIndexChanged+=delegate{ChangeRole();};
            java.TextChanged+=delegate{
                if(!detectingJava&&!completed&&!busy&&(mode.SelectedIndex==0||mode.SelectedIndex==1)) {
                    javaStatus.Text=String.IsNullOrWhiteSpace(java.Text)?"Java 8 x64 JRE is required. Download the MSI, run it, then click Detect Again. A JDK is not needed.":"Selected Java runtime will be verified before installation.";
                    javaStatus.ForeColor=Color.FromArgb(75,85,99); UpdateJavaControls();
                }
            };
            FormClosing+=delegate(object s,FormClosingEventArgs e){if(busy){e.Cancel=true;MessageBox.Show(this,"Installation is in progress.");}};
            Shown+=delegate{FitToScreen(); WrapNotes();};
            scroll.SizeChanged+=delegate{WrapNotes();};
            ChangeRole();
        }
        private void FitToScreen(){
            Rectangle a=Screen.FromControl(this).WorkingArea;
            MinimumSize=new Size(Math.Min(MinimumSize.Width,a.Width),Math.Min(MinimumSize.Height,a.Height));
            Size=new Size(Math.Min(Width,a.Width),Math.Min(Height,a.Height));
            Location=new Point(a.Left+(a.Width-Width)/2,a.Top+(a.Height-Height)/2);
        }
        private void WrapNotes(){
            int w=Math.Max(160,scroll.ClientSize.Width-scroll.Padding.Horizontal-SystemInformation.VerticalScrollBarWidth-12);
            foreach(Control c in fields.Controls){Label l=c as Label;if(l!=null && fields.GetColumnSpan(l)==3 && l.MaximumSize.Width!=w)l.MaximumSize=new Size(w,0);}
        }
        private static void Style(Label l){l.AutoSize=true;l.MaximumSize=new Size(720,0);l.ForeColor=Color.FromArgb(75,85,99);l.Margin=new Padding(0,3,0,8);}
        private static Label Note(string s){Label l=new Label{Text=s};Style(l);return l;}
        private void Wide(Control c){int r=fields.RowCount++;fields.RowStyles.Add(new RowStyle(SizeType.AutoSize));fields.Controls.Add(c,0,r);fields.SetColumnSpan(c,3);}
        private void Field(string label,TextBox b,bool file,bool newApp){
            int r=fields.RowCount++;fields.RowStyles.Add(new RowStyle(SizeType.AutoSize));
            Label caption=new Label{Text=label,AutoSize=true,Anchor=AnchorStyles.Left};fieldLabels[b]=caption;fields.Controls.Add(caption,0,r);b.Dock=DockStyle.Fill;fields.Controls.Add(b,1,r);
            Button button=new Button{Text="Browse...",AutoSize=true,Dock=DockStyle.Fill};browse[b]=button;fields.Controls.Add(button,2,r);
            button.Click+=delegate{
                if(file){using(OpenFileDialog d=new OpenFileDialog{Filter="Java executable (java.exe)|java.exe",CheckFileExists=true})if(d.ShowDialog(this)==DialogResult.OK)b.Text=d.FileName;}
                else using(FolderBrowserDialog d=new FolderBrowserDialog{Description=newApp?"Choose the parent folder for XHSI":"Select folder",ShowNewFolderButton=newApp}){
                    try{if(Directory.Exists(b.Text))d.SelectedPath=b.Text;}catch{}
                    if(d.ShowDialog(this)==DialogResult.OK)b.Text=newApp?Path.Combine(d.SelectedPath,"XHSI XP12 Community"):d.SelectedPath;
                }
            };
        }
        private LinkLabel Link(string title,string url){LinkLabel l=new LinkLabel{Text=title,AutoSize=true,Margin=new Padding(0,0,16,0)};l.LinkClicked+=delegate{OpenPath(url);};return l;}
        private void OpenPath(string p){if(String.IsNullOrWhiteSpace(p))return;try{Process.Start(new ProcessStartInfo(p){UseShellExecute=true});}catch(Exception ex){MessageBox.Show(this,ex.Message);}}
        private void EnableField(TextBox b,bool enable){b.Enabled=enable;browse[b].Enabled=enable;}
        private void ShowField(TextBox b,bool visible,bool enable){fieldLabels[b].Visible=visible;b.Visible=visible;browse[b].Visible=visible;EnableField(b,enable);}
        private void ChangeRole(){
            int i=mode.SelectedIndex;bool editable=!busy&&!completed;bool hasApp=i==0||i==1;bool hasPlugin=i==0||i==2;
            mode.Enabled=editable;weather.Visible=hasPlugin;weatherTitle.Visible=hasPlugin;weatherNote.Visible=hasPlugin;weather.Enabled=editable&&hasPlugin;
            ShowField(simulator,hasPlugin,editable&&hasPlugin);ShowField(app,hasApp,editable&&hasApp);ShowField(java,hasApp,editable&&hasApp);
            ShowField(nav,i==1,editable&&i==1);ShowField(globe,hasApp,editable&&hasApp);
            dataNote.Visible=hasApp; dataNote.Text=i==0?"Local: extracted GLOBE terrain data is required. Navigation uses the selected simulator.":"Remote: navigation and terrain are optional. Supply your own legally obtained data for those features.";
            globeLink.Visible=hasApp;runtimeLink.Visible=hasPlugin;upgrade.Visible=hasPlugin;shortcut.Visible=hasApp;
            upgrade.Enabled=editable&&hasPlugin;shortcut.Enabled=editable&&hasApp;options.Visible=!completed&&(hasPlugin||hasApp);
            UpdateJavaControls();finish.Enabled=!busy;
            if(!editable)return;
            help.Text=i==0?"Local: installs XHSI and both native plugins. Weather uses passive reception.":i==1?"Remote: installs XHSI only. Configure this workstation's LAN IPv4 address on the host in Plugins > XHSI > Settings (UDP 49020). Weather requires the RC3 host plugin.":i==2?"Host: installs telemetry and weather plugins only. No Java or terrain data required.":"Select local, remote workstation or simulator host.";
            status.Text="Review the installation options, then click Install XHSI.";status.ForeColor=Color.FromArgb(75,85,99);
            if(hasPlugin&&!triedSimulator){triedSimulator=true;simulator.Text=Detect.Simulator();}
            if(hasApp&&!triedJava)BeginJavaDetection();
            WrapNotes();
        }
        private void UpdateJavaControls(){
            int i=mode.SelectedIndex;bool hasApp=i==0||i==1;bool editable=!busy&&!completed;
            javaStatus.Visible=hasApp;javaLinks.Visible=hasApp;javaLinks.Enabled=editable&&hasApp;detectJava.Enabled=editable&&hasApp&&!detectingJava;
            EnableField(java,editable&&hasApp&&!detectingJava);
            install.Enabled=editable&&i>=0&&(!hasApp||(!detectingJava&&!String.IsNullOrWhiteSpace(java.Text)));
        }
        private void BeginJavaDetection(){
            if(busy||completed||detectingJava||(mode.SelectedIndex!=0&&mode.SelectedIndex!=1))return;
            triedJava=true; detectingJava=true;
            javaStatus.Text="Checking for a compatible Java 8 x64 runtime...";
            javaStatus.ForeColor=Color.FromArgb(75,85,99); UpdateJavaControls();
            string selected=java.Text.Trim();
            ThreadPool.QueueUserWorkItem(delegate(object x){
                string found="";
                try{found=Detect.IsJava8X64(selected)?Path.GetFullPath(selected):Detect.Java();}catch{}
                try{BeginInvoke((MethodInvoker)delegate{
                    detectingJava=false;
                    if(!busy&&!completed){
                        java.Text=found;
                        javaStatus.Text=String.IsNullOrWhiteSpace(found)?"Java 8 x64 JRE not found. Click Download Java 8 x64 JRE (.msi), run the downloaded installer, then click Detect Again. No JDK needed.":"Compatible Java 8 x64 runtime detected.";
                        javaStatus.ForeColor=String.IsNullOrWhiteSpace(found)?Color.FromArgb(155,82,25):Color.FromArgb(21,110,68);
                    }else if(!completed){triedJava=false;}
                    UpdateJavaControls();
                });}catch(InvalidOperationException){}
            });
        }
        private static string Full(TextBox b,string name,bool required){string p=b.Text.Trim();if(p.Length==0&&!required)return "";if(p.Length==0||!Path.IsPathRooted(p))throw new ArgumentException("Choose " + name + ".");return Path.GetFullPath(p);}
        private void ShowCompletion(Options o,string extra){
            bool host=o.Mode=="Host", remote=o.Mode=="Remote";
            string title=remote?"Remote workstation":host?"Simulator host":"Local simulator";
            string detail="Installation type: "+title+Environment.NewLine+Environment.NewLine;
            if(!host)detail+="Verified application and passive launcher."+Environment.NewLine+"Application: "+o.App+Environment.NewLine;
            if(!remote)detail+="Verified telemetry and weather plugins."+Environment.NewLine+"Simulator: "+o.Simulator+Environment.NewLine+"Weather acquisition: "+o.ActualWeatherMode+Environment.NewLine;
            detail+=Environment.NewLine+"Next steps"+Environment.NewLine;
            if(remote){
                detail+="On the simulator host, add this workstation's LAN IPv4 address in Plugins > XHSI > Settings (UDP 49020). Weather uses UDP 48003 from the RC3 host plugin."+Environment.NewLine;
                try{detail+=Environment.NewLine+Engine.Addresses()+Environment.NewLine;}catch(Exception ex){detail+="Could not list addresses: "+ex.Message+Environment.NewLine;}
                detail+=Environment.NewLine+"Use Launch-XHSI.cmd in the new application folder.";
            }else if(host){detail+="Start X-Plane and configure destinations in Plugins > XHSI > Settings. Manual mode requires Request / Resend RADR; Disabled mode does not acquire weather.";}
            else{detail+="Start X-Plane, then launch XHSI using Launch-XHSI.cmd in the new folder. Do not use older direct-weather launchers with the relay.";}
            if(!String.IsNullOrEmpty(extra))detail+=Environment.NewLine+Environment.NewLine+extra;
            TableLayoutPanel done=new TableLayoutPanel{Dock=DockStyle.Fill,ColumnCount=1,RowCount=3};
            done.ColumnStyles.Add(new ColumnStyle(SizeType.Percent,100));done.RowStyles.Add(new RowStyle(SizeType.AutoSize));done.RowStyles.Add(new RowStyle(SizeType.AutoSize));done.RowStyles.Add(new RowStyle(SizeType.Percent,100));
            done.Controls.Add(new Label{Text="Installation successful",AutoSize=true,Font=new Font("Segoe UI",19F,FontStyle.Bold),ForeColor=Color.FromArgb(21,110,68)},0,0);
            done.Controls.Add(new Label{Text="All selected components installed and verified.",AutoSize=true,ForeColor=Color.FromArgb(75,85,99)},0,1);
            TextBox summary=new TextBox{Text=detail,Multiline=true,ReadOnly=true,ScrollBars=ScrollBars.Vertical,Dock=DockStyle.Fill,BackColor=Color.White,BorderStyle=BorderStyle.None,Margin=new Padding(0,12,0,0)};
            done.Controls.Add(summary,0,2);completion.Controls.Add(done);scroll.Visible=false;completion.Visible=true;completion.BringToFront();options.Visible=false;
            status.Text="Installation complete. Click Finish to close Setup.";status.ForeColor=Color.FromArgb(21,110,68);
            install.Visible=false;finish.Text="Finish";open.Enabled=true;AcceptButton=finish;finish.Focus();
        }
        private void Install(object sender,EventArgs e){
            Options o=new Options();
            try{
                int i=mode.SelectedIndex;if(i<0)throw new ArgumentException("Choose an installation type.");o.Mode=i==0?"Local":i==1?"Remote":"Host";
                o.Simulator=i==1?"":Full(simulator,"the X-Plane folder",true);o.App=i==2?"":Full(app,"an application folder",true);o.Java=i==2?"":Full(java,"Java 8 x64",true);
                o.Nav=i==1?Full(nav,"navigation data",false):"";o.Globe=i==2?"":Full(globe,"GLOBE data",i==0);o.Upgrade=i!=1&&upgrade.Checked;o.Shortcut=i!=2&&shortcut.Checked;o.WeatherMode=i==1?"Preserve":(new string[]{"Preserve","Automatic","Manual","Disabled"})[weather.SelectedIndex];
                o.Log=Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.LocalApplicationData),"XHSI","SetupLogs","Setup-"+DateTime.Now.ToString("yyyyMMdd-HHmmss")+"-"+Guid.NewGuid().ToString("N").Substring(0,8)+".txt");
                if(i!=1&&!File.Exists(Path.Combine(o.Simulator,"X-Plane.exe")))throw new ArgumentException("X-Plane.exe was not found in the selected folder.");
                if(i!=2&&(Directory.Exists(o.App)||File.Exists(o.App)))throw new ArgumentException("Choose a new application folder. Existing installations are not overwritten.");
                if(i!=2&&!Detect.IsJava8X64(o.Java))throw new ArgumentException("A compatible Java 8 x64 runtime is required. Download the JRE MSI and click Detect Again, or browse to a compatible java.exe.");
                if(i!=1){
                    string[] replacements=Engine.Replacements(o.Simulator);
                    if(replacements.Length>0){
                        string question="Setup found a different installed version of:"+Environment.NewLine+Environment.NewLine+String.Join(Environment.NewLine,replacements)+Environment.NewLine+Environment.NewLine+"Simulator: "+o.Simulator+Environment.NewLine+Environment.NewLine+"The existing components will be retained in XHSI-Rollback. Allow replacement?";
                        if(MessageBox.Show(this,question,"Plugin replacement authorization",MessageBoxButtons.YesNo,MessageBoxIcon.Warning,MessageBoxDefaultButton.Button2)!=DialogResult.Yes){status.Text="Installation canceled before changes. Review your options.";return;}
                        o.Upgrade=true;upgrade.Checked=true;
                    }
                }
            }catch(Exception ex){MessageBox.Show(this,ex.Message,"Check setup options",MessageBoxButtons.OK,MessageBoxIcon.Warning);return;}
            busy=true;lastLog=o.Log;viewLog.Enabled=false;status.Text="Installing and verifying the selected components...";ChangeRole();
            ThreadPool.QueueUserWorkItem(delegate(object unused){int result=1;try{result=Engine.Run(o);}catch(Exception ex){o.Failure=ex.Message;}
                try{BeginInvoke((MethodInvoker)delegate{
                    busy=false;completed=result==0;ChangeRole();viewLog.Enabled=File.Exists(lastLog);
                    if(!completed){
                        status.Text="Installation stopped. Review the error and setup log.";status.ForeColor=Color.FromArgb(155,45,25);
                        string detail=String.IsNullOrWhiteSpace(o.Failure)?"Setup could not complete the installation.":o.Failure;
                        MessageBox.Show(this,detail+Environment.NewLine+Environment.NewLine+"Use View setup log for details. Review the selected options before retrying.","Installation stopped",MessageBoxButtons.OK,MessageBoxIcon.Error);return;
                    }
                    installedFolder=o.Mode=="Host"?Path.Combine(o.Simulator,@"Resources\plugins"):o.App;
                    string extra=o.Shortcut?Engine.Shortcut(o):"No desktop shortcut requested.";
                    ShowCompletion(o,extra);
                });}catch(InvalidOperationException){}
            });
        }
    }
    internal static class Program {
        [STAThread] private static int Main(string[] args){if(args.Length!=0)return 2;Application.EnableVisualStyles();Application.SetCompatibleTextRenderingDefault(false);using(SetupForm form=new SetupForm())Application.Run(form);return 0;}
    }
}