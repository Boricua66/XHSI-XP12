/* XHSI XP12 Community Edition - graphical setup, added 2026-12-06.
 * SPDX-License-Identifier: GPL-2.0-or-later
 * Boricua66 project. Version identification corrected 2026-12-06.
 * Existing installer behavior retained; application integrity pins refreshed.
 */
using System;
using System.Collections.Generic;
using System.Diagnostics;
using System.Drawing;
using System.IO;
using System.Security.Cryptography;
using System.Threading;
using System.Windows.Forms;
using System.Reflection;
using System.Runtime.InteropServices;

[assembly: AssemblyTitle("XHSI XP12 Community Setup")]
[assembly: AssemblyDescription("Graphical setup for XHSI XP12 Community Edition")]
[assembly: AssemblyProduct("XHSI XP12 Community Edition")]
[assembly: AssemblyVersion("1.0.2.1")]
[assembly: AssemblyFileVersion("1.0.2.1")]

namespace XhsiCommunitySetup {
    internal sealed class InstallOptions {
        public string Package, Simulator, App, Globe, Java, Log;
        public bool Upgrade, Shortcut;
    }
    internal static class Engine {
        internal const string JarName = "XHSI-XP12-Community.jar";
        internal const string PluginRelative = @"Resources\plugins\XHSI2_plugin\64\win.xpl";
        internal static string PackageRoot { get { return Path.GetFullPath(AppDomain.CurrentDomain.BaseDirectory); } }
        internal static string PackagePlugin(string root) { return Path.Combine(root, @"Plugin\XHSI2_plugin\64\win.xpl"); }
        internal static string Hash(string path) {
            using (SHA256 sha = SHA256.Create())
            using (FileStream file = File.OpenRead(path))
                return BitConverter.ToString(sha.ComputeHash(file)).Replace("-", "");
        }
        internal static string Quote(string value) {
            if (value.IndexOf('"') >= 0) throw new ArgumentException("A path contains an invalid quotation mark.");
            int trailing = 0;
            for (int i = value.Length - 1; i >= 0 && value[i] == '\\'; --i) ++trailing;
            return "\"" + value + new string('\\', trailing) + "\"";
        }
        internal static bool HasTiles(string directory) {
            if (!Directory.Exists(directory)) return false;
            long bytes = 0;
            for (char tile = 'a'; tile <= 'p'; ++tile) {
                FileInfo f = new FileInfo(Path.Combine(directory, tile + "10g"));
                if (!f.Exists) return false;
                bytes += f.Length;
            }
            return bytes == 1866240000L;
        }
        internal static void Validate(InstallOptions o) {
            if (!File.Exists(Path.Combine(o.Package, @"Installer\Install-XHSI.ps1")) ||
                !File.Exists(PackagePlugin(o.Package)) ||
                !File.Exists(Path.Combine(o.Package, "Application", JarName)))
                throw new InvalidOperationException("Extract the entire XHSI release ZIP before running Setup.exe.");
            if (!File.Exists(Path.Combine(o.Simulator, "X-Plane.exe")))
                throw new InvalidOperationException("Choose the X-Plane 12 folder containing X-Plane.exe.");
            if (Directory.Exists(o.App) || File.Exists(o.App))
                throw new InvalidOperationException("Choose a new XHSI application folder. Existing application folders are not overwritten.");
            if (!File.Exists(o.Java) || !String.Equals(Path.GetFileName(o.Java), "java.exe", StringComparison.OrdinalIgnoreCase))
                throw new InvalidOperationException("Choose the java.exe file from a Java 8 x64 installation.");
            if (!HasTiles(o.Globe))
                throw new InvalidOperationException("Choose the extracted GLOBE folder containing all 16 elevation tiles, a10g through p10g (1,866,240,000 bytes total).");
            string plugin = Path.Combine(o.Simulator, PluginRelative);
            if (File.Exists(plugin) && Hash(plugin) != Hash(PackagePlugin(o.Package)) && !o.Upgrade)
                throw new InvalidOperationException("A different XHSI plugin is already installed. Enable the plugin replacement checkbox only if you want to upgrade it. The existing installer retains rollback information.");
        }
        // All deployment is performed by the already validated PowerShell installer.
        internal static int Run(InstallOptions o) {
            Directory.CreateDirectory(Path.GetDirectoryName(o.Log));
            object sync = new object();
            using (StreamWriter log = new StreamWriter(o.Log, false)) {
                log.AutoFlush = true;
                log.WriteLine("XHSI Community Beta 2.1 graphical setup: " + DateTime.Now.ToString("o"));
                try {
                    Validate(o);
                    string powershell = Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.System), @"WindowsPowerShell\v1.0\powershell.exe");
                    string script = Path.Combine(o.Package, @"Installer\Install-XHSI.ps1");
                    string arguments = "-NoProfile -NonInteractive -ExecutionPolicy Bypass -File " + Quote(script)
                        + " -PackageRoot " + Quote(o.Package) + " -InstallDir " + Quote(o.App)
                        + " -XPlaneDir " + Quote(o.Simulator) + " -GlobeDir " + Quote(o.Globe)
                        + " -JavaExe " + Quote(o.Java) + (o.Upgrade ? " -AllowPluginUpgrade" : "");
                    ProcessStartInfo psi = new ProcessStartInfo(powershell, arguments);
                    psi.WorkingDirectory = o.Package;
                    psi.UseShellExecute = false;
                    psi.CreateNoWindow = true;
                    psi.RedirectStandardOutput = true;
                    psi.RedirectStandardError = true;
                    using (Process p = new Process()) {
                        p.StartInfo = psi;
                        p.OutputDataReceived += delegate(object s, DataReceivedEventArgs e) { if (e.Data != null) lock (sync) log.WriteLine(e.Data); };
                        p.ErrorDataReceived += delegate(object s, DataReceivedEventArgs e) { if (e.Data != null) lock (sync) log.WriteLine("STDERR: " + e.Data); };
                        if (!p.Start()) throw new InvalidOperationException("Could not start the installation engine.");
                        p.BeginOutputReadLine();
                        p.BeginErrorReadLine();
                        p.WaitForExit();
                        log.WriteLine("Installer exit code: " + p.ExitCode);
                        if (p.ExitCode != 0) return p.ExitCode;
                    }
                    string installedJar = Path.Combine(o.App, JarName);
                    string installedPlugin = Path.Combine(o.Simulator, PluginRelative);
                    if (Hash(installedJar) != Hash(Path.Combine(o.Package, "Application", JarName)) ||
                        Hash(installedPlugin) != Hash(PackagePlugin(o.Package)))
                        throw new InvalidOperationException("Installed binary integrity verification failed.");
                    foreach (string name in new string[] { "XHSI.properties", "java-path.txt", "Launch-XHSI.cmd", "Launch-XHSI-Passive.cmd" })
                        if (!File.Exists(Path.Combine(o.App, name))) throw new InvalidOperationException("Missing installed component: " + name);
                    log.WriteLine("PASS: Installed application, plugin, launchers, and configuration verified.");
                    return 0;
                } catch (Exception ex) {
                    log.WriteLine("ERROR: " + ex.Message);
                    return 1;
                }
            }
        }
        internal static string CreateShortcut(InstallOptions o) {
            object shell = null, shortcut = null;
            try {
                string desktop = Environment.GetFolderPath(Environment.SpecialFolder.DesktopDirectory);
                if (!Directory.Exists(desktop)) return "Desktop shortcut skipped: desktop folder unavailable.";
                string path = Path.Combine(desktop, "XHSI XP12 Community.lnk");
                if (File.Exists(path)) return "Existing desktop shortcut left unchanged.";
                Type type = Type.GetTypeFromProgID("WScript.Shell");
                if (type == null) return "Desktop shortcut skipped: Windows shortcut service unavailable.";
                shell = Activator.CreateInstance(type);
                shortcut = type.InvokeMember("CreateShortcut", BindingFlags.InvokeMethod, null, shell, new object[] { path });
                Type sc = shortcut.GetType();
                sc.InvokeMember("TargetPath", BindingFlags.SetProperty, null, shortcut, new object[] { Path.Combine(o.App, "Launch-XHSI.cmd") });
                sc.InvokeMember("WorkingDirectory", BindingFlags.SetProperty, null, shortcut, new object[] { o.App });
                sc.InvokeMember("Description", BindingFlags.SetProperty, null, shortcut, new object[] { "Launch XHSI XP12 Community Edition" });
                sc.InvokeMember("Save", BindingFlags.InvokeMethod, null, shortcut, null);
                return "Desktop shortcut created.";
            } catch (Exception ex) { return "Installation succeeded; desktop shortcut could not be created: " + ex.Message; }
            finally {
                if (shortcut != null && Marshal.IsComObject(shortcut)) Marshal.ReleaseComObject(shortcut);
                if (shell != null && Marshal.IsComObject(shell)) Marshal.ReleaseComObject(shell);
            }
        }
    }

    internal static class Detect {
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
        private static bool IsJava8X64(string file) {
            try {
                if (!File.Exists(file)) return false;
                ProcessStartInfo psi = new ProcessStartInfo(file, "-version");
                psi.UseShellExecute = false; psi.CreateNoWindow = true;
                psi.RedirectStandardOutput = true; psi.RedirectStandardError = true;
                using (Process p = Process.Start(psi)) {
                    if (!p.WaitForExit(3500)) { try { p.Kill(); } catch { } return false; }
                    string version = p.StandardOutput.ReadToEnd() + p.StandardError.ReadToEnd();
                    return p.ExitCode == 0 && version.IndexOf("\"1.8.", StringComparison.OrdinalIgnoreCase) >= 0 && version.IndexOf("64-Bit", StringComparison.OrdinalIgnoreCase) >= 0;
                }
            } catch { return false; }
        }
        internal static string Java() {
            List<string> paths = new List<string>();
            AddJava(paths, Environment.GetEnvironmentVariable("JAVA_HOME"));
            string programs = Environment.GetFolderPath(Environment.SpecialFolder.ProgramFiles);
            foreach (string vendor in new string[] { "Java", "Eclipse Adoptium", "AdoptOpenJDK", "Amazon Corretto", "Azul Systems", "BellSoft" }) {
                try {
                    string dir = Path.Combine(programs, vendor);
                    if (Directory.Exists(dir)) foreach (string child in Directory.GetDirectories(dir)) AddJava(paths, child);
                } catch { }
            }
            foreach (string part in (Environment.GetEnvironmentVariable("PATH") ?? "").Split(';')) {
                try { if (!String.IsNullOrWhiteSpace(part)) paths.Add(Path.Combine(part.Trim().Trim('"'), "java.exe")); } catch { }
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
        private readonly TextBox simulator = new TextBox(), app = new TextBox(), globe = new TextBox(), java = new TextBox();
        private readonly CheckBox upgrade = new CheckBox(), shortcut = new CheckBox();
        private readonly Button install = new Button(), finish = new Button(), openLog = new Button(), openFolder = new Button();
        private readonly Label status = new Label(), javaStatus = new Label();
        private readonly ProgressBar progress = new ProgressBar();
        private readonly TableLayoutPanel fields = new TableLayoutPanel();
        private readonly List<Control> inputs = new List<Control>();
        private bool busy, completed;
        private string lastLog, installedFolder;
        private readonly InstallOptions testOptions;
        internal bool InstallationSucceeded { get { return completed; } }
        public SetupForm(InstallOptions isolatedTest) {
            testOptions = isolatedTest;
            Text = "XHSI XP12 Community Edition v1.0 Beta 2.1 - Setup";
            StartPosition = FormStartPosition.CenterScreen;
            Font = new Font("Segoe UI", 10F);
            AutoScaleMode = AutoScaleMode.Dpi;
            ClientSize = new Size(820, 670); MinimumSize = new Size(730, 590);
            BackColor = Color.White;
            TableLayoutPanel layout = new TableLayoutPanel();
            layout.Dock = DockStyle.Fill; layout.ColumnCount = 1; layout.RowCount = 3;
            layout.RowStyles.Add(new RowStyle(SizeType.Absolute, 90));
            layout.RowStyles.Add(new RowStyle(SizeType.Percent, 100));
            layout.RowStyles.Add(new RowStyle(SizeType.Absolute, 66));
            Controls.Add(layout);
            Panel header = new Panel { Dock = DockStyle.Fill, BackColor = Color.FromArgb(21, 43, 66), Margin = new Padding(0) };
            Label heading = new Label { Text = "XHSI XP12 Community Edition", Font = new Font("Segoe UI", 20F, FontStyle.Bold), AutoSize = true, ForeColor = Color.White, Location = new Point(22, 15) };
            Label subtitle = new Label { Text = "Version 1.0 Beta 2.1  |  Windows x64 setup", AutoSize = true, ForeColor = Color.FromArgb(196, 215, 232), Location = new Point(24, 56) };
            header.Controls.Add(heading); header.Controls.Add(subtitle); layout.Controls.Add(header, 0, 0);
            Panel scroll = new Panel { Dock = DockStyle.Fill, AutoScroll = true, Padding = new Padding(22, 16, 22, 12), Margin = new Padding(0) };
            fields.Dock = DockStyle.Top; fields.AutoSize = true; fields.AutoSizeMode = AutoSizeMode.GrowAndShrink;
            fields.ColumnCount = 3;
            fields.ColumnStyles.Add(new ColumnStyle(SizeType.Absolute, 160));
            fields.ColumnStyles.Add(new ColumnStyle(SizeType.Percent, 100));
            fields.ColumnStyles.Add(new ColumnStyle(SizeType.Absolute, 112));
            scroll.Controls.Add(fields); layout.Controls.Add(scroll, 0, 1);
            Wide(Heading("Installation locations"));
            Wide(Note("Close X-Plane and any running XHSI instances before installing. Setup creates a new application folder."));
            Field("X-Plane 12 folder", simulator, delegate { BrowseFolder(simulator, false, "Select the folder containing X-Plane.exe."); });
            Field("XHSI application", app, delegate { BrowseFolder(app, true, "Select the parent folder for a new XHSI application directory."); });
            Wide(Heading("Required dependencies"));
            Field("Java 8 (64-bit)", java, delegate { using (OpenFileDialog dialog = new OpenFileDialog()) { dialog.Title = "Select Java 8 java.exe"; dialog.Filter = "Java executable (java.exe)|java.exe"; dialog.CheckFileExists = true; if (dialog.ShowDialog(this) == DialogResult.OK) java.Text = dialog.FileName; } });
            javaStatus.Text = "Looking for an installed Java 8 x64 runtime..."; StyleNote(javaStatus); Wide(javaStatus);
            Field("GLOBE terrain data", globe, delegate { BrowseFolder(globe, false, "Select the extracted folder containing a10g through p10g."); });
            Wide(Note("The current installer requires all 16 extracted GLOBE tiles. Java, terrain data and the Microsoft runtime are not bundled."));
            FlowLayoutPanel links = new FlowLayoutPanel { AutoSize = true, AutoSizeMode = AutoSizeMode.GrowAndShrink, Dock = DockStyle.Fill, WrapContents = true, Margin = new Padding(0, 0, 0, 12) };
            links.Controls.Add(Link("Get Java 8", "https://adoptium.net/temurin/releases/?version=8"));
            links.Controls.Add(Link("Get GLOBE data", "https://www.ngdc.noaa.gov/mgg/topo/DATATILES/elev/all10g.zip"));
            links.Controls.Add(Link("Microsoft VC++ runtime", "https://aka.ms/vc14/vc_redist.x64.exe"));
            Wide(links);
            Wide(Heading("Installation options"));
            upgrade.Text = "Allow replacement of a different XHSI plugin (rollback backup retained)"; upgrade.AutoSize = true; upgrade.Margin = new Padding(0, 2, 0, 6); Wide(upgrade); inputs.Add(upgrade);
            shortcut.Text = "Create a desktop shortcut"; shortcut.Checked = true; shortcut.AutoSize = true; shortcut.Margin = new Padding(0, 0, 0, 10); Wide(shortcut); inputs.Add(shortcut);
            status.Text = "Select your folders, then click Install XHSI."; StyleNote(status); Wide(status);
            progress.Dock = DockStyle.Fill; progress.Height = 12; progress.Style = ProgressBarStyle.Continuous; progress.Margin = new Padding(0, 5, 0, 10); Wide(progress);
            FlowLayoutPanel footer = new FlowLayoutPanel { Dock = DockStyle.Fill, FlowDirection = FlowDirection.RightToLeft, Padding = new Padding(12, 11, 12, 8), WrapContents = false, BackColor = Color.FromArgb(242, 245, 248), Margin = new Padding(0) };
            finish.Text = "Cancel"; finish.AutoSize = true; finish.Click += delegate { Close(); };
            install.Text = "Install XHSI"; install.AutoSize = true; install.BackColor = Color.FromArgb(28, 95, 155); install.ForeColor = Color.White; install.FlatStyle = FlatStyle.Flat; install.Click += InstallClick;
            openLog.Text = "View setup log"; openLog.AutoSize = true; openLog.Enabled = false; openLog.Click += delegate { OpenPath(lastLog); };
            openFolder.Text = "Open installed folder"; openFolder.AutoSize = true; openFolder.Enabled = false; openFolder.Click += delegate { OpenPath(installedFolder); };
            footer.Controls.Add(finish); footer.Controls.Add(install); footer.Controls.Add(openFolder); footer.Controls.Add(openLog); layout.Controls.Add(footer, 0, 2);
            AcceptButton = install; CancelButton = finish;
            if (testOptions == null) {
                simulator.Text = Detect.Simulator();
                app.Text = Detect.NewApp(Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.LocalApplicationData), "Programs"));
            } else {
                Text += " [isolated installation test]";
                simulator.Text = testOptions.Simulator; app.Text = testOptions.App;
                globe.Text = testOptions.Globe; java.Text = testOptions.Java;
                shortcut.Checked = false; upgrade.Checked = false;
                foreach (Control input in inputs) input.Enabled = false;
                javaStatus.Text = "Previously validated Java runtime selected for the isolated test.";
                status.Text = "Isolated test: click Install XHSI, then Finish. Only the alternate test folders will be used.";
            }
            FormClosing += delegate(object s, FormClosingEventArgs e) { if (busy) { e.Cancel = true; MessageBox.Show(this, "Installation is in progress. Closing Setup now could interrupt installation.", "Setup is working", MessageBoxButtons.OK, MessageBoxIcon.Information); } };
            if (testOptions == null) Shown += delegate { ThreadPool.QueueUserWorkItem(delegate(object unused) {
                string found = Detect.Java();
                try { BeginInvoke((MethodInvoker)delegate { if (IsDisposed || busy || completed) return; if (String.IsNullOrWhiteSpace(java.Text)) java.Text = found; javaStatus.Text = String.IsNullOrWhiteSpace(java.Text) ? "Java 8 x64 was not detected. Browse to java.exe or use the download link." : "Java selected. The installation engine will verify the runtime."; }); } catch (InvalidOperationException) { }
            }); };
        }
        private static Label Heading(string text) { return new Label { Text = text, Font = new Font("Segoe UI", 11F, FontStyle.Bold), ForeColor = Color.FromArgb(21, 43, 66), AutoSize = true, Margin = new Padding(0, 6, 0, 5) }; }
        private static void StyleNote(Label label) { label.AutoSize = true; label.ForeColor = Color.FromArgb(75, 85, 99); label.MaximumSize = new Size(690, 0); label.Margin = new Padding(0, 0, 0, 8); }
        private static Label Note(string text) { Label l = new Label { Text = text }; StyleNote(l); return l; }
        private void Wide(Control control) { int row = fields.RowCount++; fields.RowStyles.Add(new RowStyle(SizeType.AutoSize)); fields.Controls.Add(control, 0, row); fields.SetColumnSpan(control, 3); }
        private void Field(string label, TextBox box, EventHandler click) {
            int row = fields.RowCount++; fields.RowStyles.Add(new RowStyle(SizeType.AutoSize));
            Label name = new Label { Text = label, AutoSize = true, Anchor = AnchorStyles.Left, Margin = new Padding(0, 3, 8, 7) };
            box.Dock = DockStyle.Fill; box.Margin = new Padding(0, 3, 8, 7);
            Button browse = new Button { Text = "Browse...", AutoSize = true, Dock = DockStyle.Fill, Margin = new Padding(0, 0, 0, 5) };
            browse.Click += click; inputs.Add(box); inputs.Add(browse);
            fields.Controls.Add(name, 0, row); fields.Controls.Add(box, 1, row); fields.Controls.Add(browse, 2, row);
        }
        private LinkLabel Link(string text, string url) { LinkLabel link = new LinkLabel { Text = text, AutoSize = true, Margin = new Padding(0, 1, 16, 1) }; link.LinkClicked += delegate { OpenPath(url); }; return link; }
        private void OpenPath(string path) { if (String.IsNullOrWhiteSpace(path)) return; try { Process.Start(new ProcessStartInfo(path) { UseShellExecute = true }); } catch (Exception ex) { MessageBox.Show(this, ex.Message, "Unable to open", MessageBoxButtons.OK, MessageBoxIcon.Warning); } }
        private void BrowseFolder(TextBox box, bool newApp, string description) {
            using (FolderBrowserDialog dialog = new FolderBrowserDialog()) {
                dialog.Description = description; dialog.ShowNewFolderButton = true;
                try { if (Directory.Exists(box.Text)) dialog.SelectedPath = box.Text; else if (newApp && Directory.Exists(Path.GetDirectoryName(box.Text))) dialog.SelectedPath = Path.GetDirectoryName(box.Text); } catch { }
                if (dialog.ShowDialog(this) == DialogResult.OK) box.Text = newApp ? Detect.NewApp(dialog.SelectedPath) : dialog.SelectedPath;
            }
        }
        private static string FullPath(TextBox box, string label) { if (String.IsNullOrWhiteSpace(box.Text)) throw new InvalidOperationException("Select " + label + "."); string path = box.Text.Trim(); if (!Path.IsPathRooted(path)) throw new InvalidOperationException("Select a full path for " + label + "."); return Path.GetFullPath(path); }
        private void SetBusy(bool active) { busy = active; foreach (Control input in inputs) input.Enabled = !active && !completed && testOptions == null; install.Enabled = !active && !completed; finish.Enabled = !active; progress.Style = active ? ProgressBarStyle.Marquee : ProgressBarStyle.Continuous; progress.MarqueeAnimationSpeed = active ? 25 : 0; }
        private void InstallClick(object sender, EventArgs args) {
            InstallOptions o;
            try {
                o = testOptions;
                if (o == null) {
                    o = new InstallOptions { Package = Engine.PackageRoot, Simulator = FullPath(simulator, "the X-Plane 12 folder"), App = FullPath(app, "the XHSI application folder"), Globe = FullPath(globe, "the GLOBE terrain folder"), Java = FullPath(java, "java.exe"), Upgrade = upgrade.Checked, Shortcut = shortcut.Checked };
                    string logs = Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.LocalApplicationData), "XHSI", "SetupLogs");
                    o.Log = Path.Combine(logs, "Setup-" + DateTime.Now.ToString("yyyyMMdd-HHmmss") + "-" + Guid.NewGuid().ToString("N").Substring(0, 8) + ".txt");
                }
                Engine.Validate(o);
            } catch (Exception ex) { MessageBox.Show(this, ex.Message, "Check installation settings", MessageBoxButtons.OK, MessageBoxIcon.Information); return; }
            lastLog = o.Log; openLog.Enabled = false; status.Text = "Installing and verifying XHSI. Please keep the installer open."; SetBusy(true);
            ThreadPool.QueueUserWorkItem(delegate(object unused) {
                int result = 1; string extra = "";
                try {
                    result = Engine.Run(o);
                    if (result == 0 && o.Shortcut) { extra = Engine.CreateShortcut(o); try { File.AppendAllText(o.Log, extra + Environment.NewLine); } catch { } }
                } catch (Exception ex) { extra = ex.Message; }
                try { BeginInvoke((MethodInvoker)delegate {
                    completed = result == 0; SetBusy(false); openLog.Enabled = File.Exists(lastLog);
                    if (completed) { installedFolder = o.App; openFolder.Enabled = true; finish.Text = "Finish"; progress.Value = 100; status.Text = (testOptions == null ? "XHSI is installed successfully. Start X-Plane, then launch XHSI from the installed folder or desktop shortcut." : "Isolated installation succeeded. Click Finish to complete package verification.") + (String.IsNullOrEmpty(extra) ? "" : " " + extra); status.ForeColor = Color.FromArgb(21, 110, 68); }
                    else { progress.Value = 0; status.Text = "Installation did not complete. Open the setup log for details. " + extra; status.ForeColor = Color.FromArgb(155, 45, 35); MessageBox.Show(this, "Installation did not complete. Review the setup log and any rollback information before trying again.", "Installation stopped", MessageBoxButtons.OK, MessageBoxIcon.Warning); }
                }); } catch (InvalidOperationException) { }
            });
        }
    }
    internal static class Program {
        [STAThread]
        private static int Main(string[] args) {
            // Developer acceptance mode displays the actual setup interface, but
            // locks it to explicit alternate directories and disables desktop shortcuts.
            InstallOptions test = null;
            if (args.Length != 0) {
                if (args.Length != 6 || args[0] != "--test-ui") return 2;
                try { test = new InstallOptions { Package = Engine.PackageRoot, Simulator = Path.GetFullPath(args[1]), App = Path.GetFullPath(args[2]), Globe = Path.GetFullPath(args[3]), Java = Path.GetFullPath(args[4]), Log = Path.GetFullPath(args[5]), Upgrade = false, Shortcut = false }; }
                catch { return 1; }
            }
            Application.EnableVisualStyles(); Application.SetCompatibleTextRenderingDefault(false);
            using (SetupForm form = new SetupForm(test)) {
                Application.Run(form);
                return test == null || form.InstallationSucceeded ? 0 : 1;
            }
        }
    }
}